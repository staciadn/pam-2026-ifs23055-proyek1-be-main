package org.delcom.helpers

import kotlinx.coroutines.Dispatchers
import org.delcom.dao.RefreshTokenDAO
import org.delcom.dao.SongDAO
import org.delcom.dao.UserDAO
import org.delcom.entities.RefreshToken
import org.delcom.entities.Song
import org.delcom.entities.User
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

suspend fun <T> suspendTransaction(block: Transaction.() -> T): T =
    newSuspendedTransaction(Dispatchers.IO, statement = block)

fun userDAOToModel(dao: UserDAO) = User(
    id        = dao.id.value.toString(),
    name      = dao.name,
    username  = dao.username,
    password  = dao.password,
    photo     = dao.photo,
    createdAt = dao.createdAt,
    updatedAt = dao.updatedAt,
)

fun refreshTokenDAOToModel(dao: RefreshTokenDAO) = RefreshToken(
    id           = dao.id.value.toString(),
    userId       = dao.userId.toString(),
    refreshToken = dao.refreshToken,
    authToken    = dao.authToken,
    createdAt    = dao.createdAt,
)

fun songDAOToModel(dao: SongDAO) = Song(
    id          = dao.id.value.toString(),
    userId      = dao.userId.toString(),
    title       = dao.title,
    artist      = dao.artist,
    album       = dao.album,
    genre       = dao.genre,
    duration    = dao.duration,
    releaseYear = dao.releaseYear,
    rating      = dao.rating.toDouble(),
    description = dao.description,
    coverImage  = dao.coverImage,
    createdAt   = dao.createdAt,
    updatedAt   = dao.updatedAt,
)
