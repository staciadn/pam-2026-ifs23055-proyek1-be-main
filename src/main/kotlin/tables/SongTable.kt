package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object SongTable : UUIDTable("songs") {
    val userId      = uuid("user_id")
    val title       = varchar("title", 200)
    val artist      = varchar("artist", 150)
    val album       = varchar("album", 150).nullable()
    val genre       = varchar("genre", 100)
    val duration    = integer("duration").default(0)       // durasi dalam detik
    val releaseYear = integer("release_year").nullable()
    val rating      = decimal("rating", 3, 1).default(0.0.toBigDecimal()) // 0.0 - 10.0
    val description = text("description").nullable()
    val coverImage  = text("cover_image").nullable()
    val createdAt   = timestamp("created_at")
    val updatedAt   = timestamp("updated_at")
}
