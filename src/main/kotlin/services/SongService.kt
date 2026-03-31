package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.delcom.data.*
import org.delcom.helpers.*
import org.delcom.repositories.ISongRepository
import org.delcom.repositories.IUserRepository
import java.io.File
import java.util.UUID

class SongService(
    private val userRepo : IUserRepository,
    private val songRepo : ISongRepository,
) {
    // GET /songs?search=&page=&perPage=&genre=&minRating=
    suspend fun getAll(call: ApplicationCall) {
        val user      = ServiceHelper.getAuthUser(call, userRepo)
        val search    = call.request.queryParameters["search"]    ?: ""
        val page      = call.request.queryParameters["page"]?.toIntOrNull()      ?: 1
        val perPage   = call.request.queryParameters["perPage"]?.toIntOrNull()   ?: 10
        val genre     = call.request.queryParameters["genre"]
        val minRating = call.request.queryParameters["minRating"]?.toDoubleOrNull()
        val songs     = songRepo.getAll(user.id, search, page, perPage, genre, minRating)
        call.respond(DataResponse("success", "Berhasil mengambil daftar lagu", mapOf("songs" to songs)))
    }

    // GET /songs/stats
    suspend fun getStats(call: ApplicationCall) {
        val user  = ServiceHelper.getAuthUser(call, userRepo)
        val stats = songRepo.getHomeStats(user.id)
        call.respond(DataResponse("success", "Berhasil mengambil statistik musik",
            SongStatsResponse(stats)))
    }

    // GET /songs/{id}
    suspend fun getById(call: ApplicationCall) {
        val songId = call.parameters["id"] ?: throw AppException(400, "ID lagu tidak valid!")
        val user   = ServiceHelper.getAuthUser(call, userRepo)
        val song   = songRepo.getById(songId)
        if (song == null || song.userId != user.id) throw AppException(404, "Lagu tidak ditemukan!")
        call.respond(DataResponse("success", "Berhasil mengambil data lagu", mapOf("song" to song)))
    }

    // POST /songs
    suspend fun post(call: ApplicationCall) {
        val user      = ServiceHelper.getAuthUser(call, userRepo)
        val request   = call.receive<SongRequest>()
        request.userId = user.id
        val validator = ValidatorHelper(request.toMap())
        validator.required("title",  "Judul lagu tidak boleh kosong")
        validator.required("artist", "Nama artis tidak boleh kosong")
        validator.required("genre",  "Genre tidak boleh kosong")
        validator.validate()
        val songId = songRepo.create(request.toEntity())
        call.respond(DataResponse("success", "Berhasil menambahkan lagu", mapOf("songId" to songId)))
    }

    // PUT /songs/{id}
    suspend fun put(call: ApplicationCall) {
        val songId  = call.parameters["id"] ?: throw AppException(400, "ID lagu tidak valid!")
        val user    = ServiceHelper.getAuthUser(call, userRepo)
        val request = call.receive<SongRequest>()
        request.userId = user.id
        val validator = ValidatorHelper(request.toMap())
        validator.required("title",  "Judul lagu tidak boleh kosong")
        validator.required("artist", "Nama artis tidak boleh kosong")
        validator.required("genre",  "Genre tidak boleh kosong")
        validator.validate()
        val old = songRepo.getById(songId)
        if (old == null || old.userId != user.id) throw AppException(404, "Lagu tidak ditemukan!")
        request.coverImage = old.coverImage
        if (!songRepo.update(user.id, songId, request.toEntity()))
            throw AppException(400, "Gagal memperbarui lagu!")
        call.respond(DataResponse("success", "Berhasil memperbarui lagu", null))
    }

    // PUT /songs/{id}/cover
    suspend fun putCover(call: ApplicationCall) {
        val songId  = call.parameters["id"] ?: throw AppException(400, "ID lagu tidak valid!")
        val user    = ServiceHelper.getAuthUser(call, userRepo)
        val request = SongRequest()
        request.userId = user.id
        val multipart = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)
        multipart.forEachPart { part ->
            when (part) {
                is PartData.FileItem -> {
                    val ext      = part.originalFileName?.substringAfterLast('.', "")?.let { if (it.isNotEmpty()) ".$it" else "" } ?: ""
                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/songs/$fileName"
                    withContext(Dispatchers.IO) {
                        val file = File(filePath)
                        file.parentFile.mkdirs()
                        part.provider().copyAndClose(file.writeChannel())
                        request.coverImage = filePath
                    }
                }
                else -> {}
            }
            part.dispose()
        }
        if (request.coverImage == null) throw AppException(400, "Cover image tidak tersedia!")
        val old = songRepo.getById(songId)
        if (old == null || old.userId != user.id) throw AppException(404, "Lagu tidak ditemukan!")
        request.apply {
            title = old.title; artist = old.artist; album = old.album; genre = old.genre
            duration = old.duration; releaseYear = old.releaseYear; rating = old.rating
            description = old.description
        }
        if (!songRepo.update(user.id, songId, request.toEntity()))
            throw AppException(400, "Gagal memperbarui cover lagu!")
        old.coverImage?.let { File(it).takeIf { f -> f.exists() }?.delete() }
        call.respond(DataResponse("success", "Berhasil mengubah cover lagu", null))
    }

    // DELETE /songs/{id}
    suspend fun delete(call: ApplicationCall) {
        val songId = call.parameters["id"] ?: throw AppException(400, "ID lagu tidak valid!")
        val user   = ServiceHelper.getAuthUser(call, userRepo)
        val old    = songRepo.getById(songId)
        if (old == null || old.userId != user.id) throw AppException(404, "Lagu tidak ditemukan!")
        if (!songRepo.delete(user.id, songId)) throw AppException(400, "Gagal menghapus lagu!")
        old.coverImage?.let { File(it).takeIf { f -> f.exists() }?.delete() }
        call.respond(DataResponse("success", "Berhasil menghapus lagu", null))
    }

    // GET /images/songs/{id}
    suspend fun getCover(call: ApplicationCall) {
        val songId = call.parameters["id"] ?: throw AppException(400, "ID lagu tidak valid!")
        val song   = songRepo.getById(songId) ?: return call.respond(HttpStatusCode.NotFound)
        if (song.coverImage == null) throw AppException(404, "Lagu belum memiliki cover image")
        val file = File(song.coverImage!!)
        if (!file.exists()) throw AppException(404, "Cover image tidak tersedia")
        call.respondFile(file)
    }
}
