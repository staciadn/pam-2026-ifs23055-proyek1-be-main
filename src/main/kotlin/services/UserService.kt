package org.delcom.services

import io.ktor.http.HttpStatusCode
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
import org.delcom.repositories.IRefreshTokenRepository
import org.delcom.repositories.IUserRepository
import java.io.File
import java.util.UUID

class UserService(
    private val userRepo         : IUserRepository,
    private val refreshTokenRepo : IRefreshTokenRepository,
) {
    suspend fun getMe(call: ApplicationCall) {
        val user = ServiceHelper.getAuthUser(call, userRepo)
        call.respond(DataResponse("success", "Berhasil mengambil informasi akun saya",
            mapOf("user" to UserResponse(id = user.id, name = user.name, username = user.username,
                createdAt = user.createdAt, updatedAt = user.updatedAt))))
    }

    suspend fun putMe(call: ApplicationCall) {
        val user      = ServiceHelper.getAuthUser(call, userRepo)
        val request   = call.receive<AuthRequest>()
        val validator = ValidatorHelper(request.toMap())
        validator.required("name",     "Nama tidak boleh kosong")
        validator.required("username", "Username tidak boleh kosong")
        validator.validate()

        val existUser = userRepo.getByUsername(request.username)
        if (existUser != null && existUser.username != user.username)
            throw AppException(409, "Akun dengan username ini sudah terdaftar!")

        user.name     = request.name
        user.username = request.username
        if (!userRepo.update(user.id, user)) throw AppException(400, "Gagal memperbarui data profile!")
        call.respond(DataResponse("success", "Berhasil mengubah data profile", null))
    }

    suspend fun putMyPhoto(call: ApplicationCall) {
        val user       = ServiceHelper.getAuthUser(call, userRepo)
        var newPhoto: String? = null
        val multipart  = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)
        multipart.forEachPart { part ->
            when (part) {
                is PartData.FileItem -> {
                    val ext      = part.originalFileName?.substringAfterLast('.', "")?.let { if (it.isNotEmpty()) ".$it" else "" } ?: ""
                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/users/$fileName"
                    withContext(Dispatchers.IO) {
                        val file = File(filePath)
                        file.parentFile.mkdirs()
                        part.provider().copyAndClose(file.writeChannel())
                        newPhoto = filePath
                    }
                }
                else -> {}
            }
            part.dispose()
        }
        if (newPhoto == null) throw AppException(404, "Photo profile tidak tersedia!")
        val oldPhoto = user.photo
        user.photo   = newPhoto
        if (!userRepo.update(user.id, user)) throw AppException(400, "Gagal memperbarui photo profile!")
        oldPhoto?.let { File(it).takeIf { f -> f.exists() }?.delete() }
        call.respond(DataResponse("success", "Berhasil mengubah photo profile", null))
    }

    suspend fun putMyPassword(call: ApplicationCall) {
        val user      = ServiceHelper.getAuthUser(call, userRepo)
        val request   = call.receive<AuthRequest>()
        val validator = ValidatorHelper(request.toMap())
        validator.required("newPassword", "Kata sandi baru tidak boleh kosong")
        validator.required("password",    "Kata sandi lama tidak boleh kosong")
        validator.validate()

        if (!verifyPassword(request.password, user.password))
            throw AppException(404, "Kata sandi lama tidak valid!")

        user.password = hashPassword(request.newPassword)
        if (!userRepo.update(user.id, user)) throw AppException(400, "Gagal mengubah kata sandi!")
        refreshTokenRepo.deleteByUserId(user.id)
        call.respond(DataResponse("success", "Berhasil mengubah kata sandi", null))
    }

    suspend fun getPhoto(call: ApplicationCall) {
        val userId = call.parameters["id"] ?: throw AppException(400, "User ID tidak valid!")
        val user   = userRepo.getById(userId) ?: throw AppException(404, "User tidak ditemukan!")
        if (user.photo == null) throw AppException(404, "User belum memiliki photo profile")
        val file = File(user.photo!!)
        if (!file.exists()) throw AppException(404, "Photo profile tidak tersedia")
        call.respondFile(file)
    }
}
