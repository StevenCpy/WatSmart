package com.example.plugins

import Users
import com.example.database
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            val collection = database.getCollection<Users>("users")
            collection.find<Users>().limit(1).collect {
                println(it)
            }
            call.respondText("Hello World!")
        }
    }
}
