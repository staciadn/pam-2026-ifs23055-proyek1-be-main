package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class SongStatsData(
    val total        : Long   = 0,
    val totalGenres  : Long   = 0,
    val avgRating    : Double = 0.0,
    val topGenre     : String = "-"
)

@Serializable
data class SongStatsResponse(
    val stats: SongStatsData
)
