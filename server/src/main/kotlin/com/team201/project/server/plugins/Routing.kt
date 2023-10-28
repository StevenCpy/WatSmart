package com.team201.project.server.plugins

import ErrorResponse
import UserRegistration
import UserLogin
import UserLoginRegistrationResponse
import com.mongodb.ErrorCategory
import com.mongodb.MongoWriteException
import com.mongodb.client.model.Filters
import com.team201.project.server.MongoSingleton
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.flow.firstOrNull


fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

        post("/register") {
            val userBody = call.receive<UserRegistration>()
            val newUser = UserRegistration(
                username = userBody.username,
                name = userBody.name,
                password = userBody.password,
            )
            val collection = MongoSingleton.database.getCollection<UserRegistration>("users")
            try {
                collection.insertOne(newUser)
                call.respond(UserLoginRegistrationResponse(true))
            } catch (e: MongoWriteException) {
                if (e.error.category === ErrorCategory.DUPLICATE_KEY) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        UserLoginRegistrationResponse(
                            false,
                            "This username already exists. Please try again with a different username."
                        )
                    )
                }
            }
        }

        // login page post request
        post("/login") {
            val loginParams = call.receive<UserLogin>()

            // TODO: use hashed password instead
            // authentication
            val collection = MongoSingleton.database.getCollection<UserRegistration>("users")
            val queryFilter = Filters.and(
                Filters.eq("username", loginParams.username),
                Filters.eq("password", loginParams.password)
            )
            val user = collection.find<UserRegistration>(queryFilter).firstOrNull()

            if (user == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    UserLoginRegistrationResponse(false, "Incorrect username or password. Please try again.")
                )
            } else {
                call.respond(HttpStatusCode.OK, UserLoginRegistrationResponse(true))
            }
        }
    }
}
