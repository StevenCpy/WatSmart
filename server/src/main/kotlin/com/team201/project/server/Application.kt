package com.team201.project.server

import User
import UserLogin
import com.team201.project.server.plugins.configureRouting
import com.team201.project.server.plugins.configureSecurity
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.requestvalidation.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun main() {
    // setup single database connection
    MongoSingleton.database
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    install(RequestValidation) {
        // validate registration input
        validate<User> { user ->
            if (user.password.length < 6)
                ValidationResult.Invalid("The password should be more than 6 characters in length.")
            else if (user.username.trim().isEmpty()) {
                ValidationResult.Invalid("The username cannot be empty.")
            }
            else ValidationResult.Valid
        }

        // validate login input
        validate<UserLogin> { loginParams ->
            if (loginParams.username.isEmpty()) {
                ValidationResult.Invalid("The username cannot be empty")
            }
            else if (loginParams.password.isEmpty()) {
                ValidationResult.Invalid("The password cannot be empty")
            }
            else ValidationResult.Valid
        }
    }
    install(StatusPages) {
        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to cause.reasons.joinToString()))
        }
    }
    install(ContentNegotiation) {
        json()
    }
    configureSecurity()
    configureRouting()
}
