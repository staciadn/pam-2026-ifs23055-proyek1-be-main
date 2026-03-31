package org.delcom.repositories

import org.delcom.data.SongStatsData
import org.delcom.entities.Song

interface ISongRepository {
    suspend fun getAll(userId: String, search: String, page: Int, perPage: Int, genre: String?, minRating: Double?): List<Song>
    suspend fun getHomeStats(userId: String): SongStatsData
    suspend fun getById(songId: String): Song?
    suspend fun create(song: Song): String
    suspend fun update(userId: String, songId: String, newSong: Song): Boolean
    suspend fun delete(userId: String, songId: String): Boolean
}
