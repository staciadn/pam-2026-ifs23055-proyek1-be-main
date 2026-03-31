package org.delcom.entities

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Song(
    var id          : String  = UUID.randomUUID().toString(),
    var userId      : String,
    var title       : String,
    var artist      : String,
    var album       : String? = null,
    var genre       : String,
    var duration    : Int     = 0,
    var releaseYear : Int?    = null,
    var rating      : Double  = 0.0,
    var description : String? = null,
    var coverImage  : String? = null,

    @Contextual
    val createdAt: Instant = Clock.System.now(),
    @Contextual
    var updatedAt: Instant = Clock.System.now(),
)
