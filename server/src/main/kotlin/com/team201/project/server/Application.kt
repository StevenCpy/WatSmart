package com.team201.project.server

import ErrorResponse
import Note
import NoteClient
import Task
import TaskClient
import UserLogin
import UserRegistration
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
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

fun main() {
    // setup single database connection
    MongoSingleton.database
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

@OptIn(ExperimentalSerializationApi::class)
fun Application.module() {
    install(RequestValidation) {
        // validate registration input
        validate<UserRegistration> { user ->
            if (user.password.length < 6)
                ValidationResult.Invalid("The password should be more than 6 characters in length.")
            else if (user.username.trim().isEmpty()) {
                ValidationResult.Invalid("The username cannot be empty.")
            }
            else ValidationResult.Valid
        }

        // validate login input
        validate<UserLogin> { loginParams ->
            if (loginParams.username.trim().isEmpty()) {
                ValidationResult.Invalid("The username cannot be empty.")
            }
            else if (loginParams.password.isEmpty()) {
                ValidationResult.Invalid("The password cannot be empty.")
            }
            else ValidationResult.Valid
        }

        // validate notes input
        validate<NoteClient> { noteParams ->
            if (noteParams.username.trim().isEmpty()) {
                ValidationResult.Invalid("You need to be authenticated to create/update notes.")
            }
            else if (noteParams.title.isEmpty()) {
                ValidationResult.Invalid("A title is required for a note.")
            }
            else ValidationResult.Valid
        }

        validate<TaskClient> { taskParams ->
            if (taskParams.deadline < System.currentTimeMillis() / 1000) {
                ValidationResult.Invalid("The task deadline cannot be in the past.")
            }
            else ValidationResult.Valid
        }
    }
    install(StatusPages) {
        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.reasons.joinToString()))
        }
    }
    install(ContentNegotiation) {
        json(Json {
            explicitNulls = false
        })
    }
    configureSecurity()
    configureRouting()
}
