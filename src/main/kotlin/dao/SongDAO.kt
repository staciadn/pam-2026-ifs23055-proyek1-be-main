package org.delcom.dao

import org.delcom.tables.SongTable
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import org.jetbrains.exposed.dao.id.EntityID
import java.util.UUID

class SongDAO(id: EntityID<UUID>) : Entity<UUID>(id) {
    companion object : EntityClass<UUID, SongDAO>(SongTable)

    var userId      by SongTable.userId
    var title       by SongTable.title
    var artist      by SongTable.artist
    var album       by SongTable.album
    var genre       by SongTable.genre
    var duration    by SongTable.duration
    var releaseYear by SongTable.releaseYear
    var rating      by SongTable.rating
    var description by SongTable.description
    var coverImage  by SongTable.coverImage
    var createdAt   by SongTable.createdAt
    var updatedAt   by SongTable.updatedAt
}
