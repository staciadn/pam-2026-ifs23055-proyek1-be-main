package org.delcom.data

import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import org.delcom.entities.Song

@Serializable
data class SongRequest(
    var userId      : String  = "",
    var title       : String  = "",
    var artist      : String  = "",
    var album       : String? = null,
    var genre       : String  = "",
    var duration    : Int     = 0,
    var releaseYear : Int?    = null,
    var rating      : Double  = 0.0,
    var description : String? = null,
    var coverImage  : String? = null,
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "userId"      to userId,
        "title"       to title,
        "artist"      to artist,
        "album"       to album,
        "genre"       to genre,
        "duration"    to duration,
        "releaseYear" to releaseYear,
        "rating"      to rating,
        "description" to description,
        "coverImage"  to coverImage,
    )

    fun toEntity(): Song = Song(
        userId      = userId,
        title       = title,
        artist      = artist,
        album       = album,
        genre       = genre,
        duration    = duration,
        releaseYear = releaseYear,
        rating      = rating,
        description = description,
        coverImage  = coverImage,
        updatedAt   = Clock.System.now()
    )
}
