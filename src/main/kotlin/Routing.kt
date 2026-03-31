package org.delcom

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppException
import org.delcom.data.ErrorResponse
import org.delcom.helpers.JWTConstants
import org.delcom.helpers.parseMessageToMap
import org.delcom.services.SongService
import org.delcom.services.AuthService
import org.delcom.services.UserService
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    val songService : SongService by inject()
    val authService : AuthService by inject()
    val userService : UserService by inject()

    install(StatusPages) {
        exception<AppException> { call, cause ->
            val dataMap = parseMessageToMap(cause.message)
            call.respond(
                status  = HttpStatusCode.fromValue(cause.code),
                message = ErrorResponse(
                    status  = "fail",
                    message = if (dataMap.isEmpty()) cause.message else "Data yang dikirimkan tidak valid!",
                    data    = if (dataMap.isEmpty()) null else dataMap.toString()
                )
            )
        }
        exception<Throwable> { call, cause ->
            call.respond(
                status  = HttpStatusCode.fromValue(500),
                message = ErrorResponse(status = "error", message = cause.message ?: "Unknown error", data = "")
            )
        }
    }

    routing {
        get("/") {
            call.respondText("API Rekomendasi Musik berjalan. Dibuat oleh Stacia Andani Siallagan dengan NIM ifs23055.")
        }

        // Auth routes
        route("/auth") {
            post("/login")         { authService.postLogin(call) }
            post("/register")      { authService.postRegister(call) }
            post("/refresh-token") { authService.postRefreshToken(call) }
            post("/logout")        { authService.postLogout(call) }
        }

        authenticate(JWTConstants.NAME) {
            // User routes
            route("/users") {
                get("/me")          { userService.getMe(call) }
                put("/me")          { userService.putMe(call) }
                put("/me/password") { userService.putMyPassword(call) }
                put("/me/photo")    { userService.putMyPhoto(call) }
            }

            // Song / Rekomendasi routes
            route("/songs") {
                get("/stats")       { songService.getStats(call) }    // statistik home
                get               { songService.getAll(call) }         // list + search + filter + pagination
                post              { songService.post(call) }           // tambah lagu
                get("/{id}")      { songService.getById(call) }        // detail lagu
                put("/{id}")      { songService.put(call) }            // update lagu
                put("/{id}/cover") { songService.putCover(call) }      // update cover
                delete("/{id}")   { songService.delete(call) }         // hapus lagu
            }
        }

        // Static image serving
        route("/images") {
            get("users/{id}")    { userService.getPhoto(call) }
            get("songs/{id}")    { songService.getCover(call) }
        }
    }
}
