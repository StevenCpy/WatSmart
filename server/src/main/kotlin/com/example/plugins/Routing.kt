package com.example.plugins

import User
import com.example.database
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
            collection.insertOne(newUser)
            call.respond(newUser)
        }
    }
}
