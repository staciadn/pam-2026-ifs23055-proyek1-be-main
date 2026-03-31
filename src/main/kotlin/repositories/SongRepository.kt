package org.delcom.repositories

import org.delcom.dao.SongDAO
import org.delcom.data.SongStatsData
import org.delcom.entities.Song
import org.delcom.helpers.songDAOToModel
import org.delcom.helpers.suspendTransaction
import org.delcom.tables.SongTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.lowerCase
import org.jetbrains.exposed.sql.or
import java.util.UUID

class SongRepository : ISongRepository {

    override suspend fun getAll(
        userId: String, search: String, page: Int, perPage: Int,
        genre: String?, minRating: Double?
    ): List<Song> = suspendTransaction {
        var query = SongDAO.find { SongTable.userId eq UUID.fromString(userId) }

        if (search.isNotBlank()) {
            query = SongDAO.find {
                (SongTable.userId eq UUID.fromString(userId)) and
                        ((SongTable.title.lowerCase() like "%${search.lowercase()}%") or
                         (SongTable.artist.lowerCase() like "%${search.lowercase()}%"))
            }
        }

        val allResults = query.orderBy(SongTable.createdAt to SortOrder.DESC).map(::songDAOToModel)
        val filteredGenre  = if (!genre.isNullOrBlank()) allResults.filter { it.genre.equals(genre, ignoreCase = true) } else allResults
        val filteredRating = if (minRating != null) filteredGenre.filter { it.rating >= minRating } else filteredGenre
        val offset = (page - 1) * perPage
        filteredRating.drop(offset).take(perPage)
    }

    override suspend fun getHomeStats(userId: String): SongStatsData = suspendTransaction {
        val songs = SongDAO.find { SongTable.userId eq UUID.fromString(userId) }.map(::songDAOToModel)
        val avgRating  = if (songs.isEmpty()) 0.0 else songs.sumOf { it.rating } / songs.size
        val genreGroup = songs.groupBy { it.genre }
        val topGenre   = genreGroup.maxByOrNull { it.value.size }?.key ?: "-"
        SongStatsData(
            total       = songs.size.toLong(),
            totalGenres = genreGroup.size.toLong(),
            avgRating   = Math.round(avgRating * 10.0) / 10.0,
            topGenre    = topGenre
        )
    }

    override suspend fun getById(songId: String): Song? = suspendTransaction {
        SongDAO.find { SongTable.id eq UUID.fromString(songId) }
            .limit(1).map(::songDAOToModel).firstOrNull()
    }

    override suspend fun create(song: Song): String = suspendTransaction {
        val dao = SongDAO.new {
            userId      = UUID.fromString(song.userId)
            title       = song.title
            artist      = song.artist
            album       = song.album
            genre       = song.genre
            duration    = song.duration
            releaseYear = song.releaseYear
            rating      = song.rating.toBigDecimal()
            description = song.description
            coverImage  = song.coverImage
            createdAt   = song.createdAt
            updatedAt   = song.updatedAt
        }
        dao.id.value.toString()
    }

    override suspend fun update(userId: String, songId: String, newSong: Song): Boolean = suspendTransaction {
        val dao = SongDAO.find {
            (SongTable.id eq UUID.fromString(songId)) and (SongTable.userId eq UUID.fromString(userId))
        }.limit(1).firstOrNull()
        if (dao != null) {
            dao.title       = newSong.title
            dao.artist      = newSong.artist
            dao.album       = newSong.album
            dao.genre       = newSong.genre
            dao.duration    = newSong.duration
            dao.releaseYear = newSong.releaseYear
            dao.rating      = newSong.rating.toBigDecimal()
            dao.description = newSong.description
            dao.coverImage  = newSong.coverImage
            dao.updatedAt   = newSong.updatedAt
            true
        } else false
    }

    override suspend fun delete(userId: String, songId: String): Boolean = suspendTransaction {
        SongTable.deleteWhere {
            (SongTable.id eq UUID.fromString(songId)) and (SongTable.userId eq UUID.fromString(userId))
        } >= 1
    }
}
