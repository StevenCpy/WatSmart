package com.team201.project.server.plugins

import User
import com.team201.project.server.database
import com.mongodb.ErrorCategory
import com.mongodb.MongoWriteException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        post("/register") {
            val userBody = call.receive<User>()
            val newUser = User(
                username = userBody.username,
                name = userBody.name,
                password = userBody.password,
            )
            val collection = database.getCollection<User>("users")
            try {
                collection.insertOne(newUser)
                call.respond(newUser)
            } catch (e: MongoWriteException) {
                if (e.error.category === ErrorCategory.DUPLICATE_KEY) {
                    call.respond(HttpStatusCode.InternalServerError,
                        mapOf("error" to "This username already exists. Please try again with a different username."))
                }
            }
        }
    }
}
