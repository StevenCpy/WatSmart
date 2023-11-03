package com.team201.project.server.plugins

import Note
import NoteResponse
import UserRegistration
import UserLogin
import UserLoginRegistrationResponse
import com.mongodb.ErrorCategory
import com.mongodb.MongoWriteException
import com.mongodb.client.model.Filters
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.model.Updates
import com.team201.project.server.MongoSingleton
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import org.bson.types.ObjectId


fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

        // endpoint for user registration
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

        // endpoint for user login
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

        // endpoint for note creation
        post("/notes") {
            val noteBody = call.receive<Note>()
            val newNote = Note(
                username = noteBody.username,
                title = noteBody.title,
                content = noteBody.content,
            )
            // TODO: add check/constraint for username and make sure it exists
            val collection = MongoSingleton.database.getCollection<Note>("notes")
            try {
                val res = collection.insertOne(newNote)
                call.respond(NoteResponse(res.insertedId?.asObjectId()?.value.toString(), true))
            } catch (e: MongoWriteException) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    NoteResponse(
                        null,
                        false,
                        e.message
                    )
                )
            }
        }

        // endpoint for note update
        put("/notes/{noteId}") {
            if (call.parameters["noteId"] != null) {
                val noteBody = call.receive<Note>()
                val collection = MongoSingleton.database.getCollection<Note>("notes")
                try {
                    collection.updateOne(
                        Filters.eq("_id", ObjectId(call.parameters["noteId"])),
                        Updates.combine(Updates.set("title", noteBody.title), Updates.set("content", noteBody.content)),
                        UpdateOptions().upsert(true)
                    )
                    call.respond(NoteResponse(call.parameters["noteId"], true))
                } catch (e: MongoWriteException) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        NoteResponse(
                            null,
                            false,
                            e.message
                        )
                    )
                }
            }
        }


        // endpoint for retrieve all the notes of a user
        get("/notes") {
            val userName = call.request.queryParameters["username"]
            if (userName == null) {
                call.respond(HttpStatusCode.BadRequest, NoteResponse(noteId = "", success = false,
                    error = "missing user name"))
                return@get
            }
            val collection = MongoSingleton.database.getCollection<Note>("notes")
            val notes = collection.find(Filters.eq("username", userName.trim())).toList()

            call.respond(HttpStatusCode.OK, notes)
        }

        // endpoint for retrieve a specific note
        // assume the user has authority
        get("/notes/{noteId}") {
            val noteId = call.parameters["noteId"]
            if (noteId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null, success = false,
                        error = "missing noteId"
                    )
                )
                return@get
            }

            try {
                val collection = MongoSingleton.database.getCollection<Note>("notes")
                val note = collection.find(Filters.eq("_id", ObjectId(noteId))).firstOrNull()
                call.respond(HttpStatusCode.OK, note ?: return@get)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, NoteResponse(
                    noteId = "",
                    success = false,
                    error = "Invalid noteId format"
                ))
            }
        }

        // endpoint for deleting the node
        // assume safe client-side access
        delete("/notes/{noteId}") {
            val noteId = call.parameters["noteId"]
            if (noteId == null) {
                call.respond(HttpStatusCode.BadRequest, NoteResponse(noteId = null, success = false,
                    error = "missing noteId"))
            }

            val collection = MongoSingleton.database.getCollection<Note>("notes")
            try {
                val objectId = ObjectId(noteId)
                val queryFilter = Filters.and(
                    Filters.eq("_id", objectId)
                )

                val result = collection.deleteOne(queryFilter)

                if (result.deletedCount > 0) {
                    call.respond(HttpStatusCode.OK, NoteResponse(noteId, true))
                } else {
                    call.respond(HttpStatusCode.NotFound, NoteResponse(noteId, false,"note not found"))
                }

            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, NoteResponse(
                    noteId = "",
                    success = false,
                    error = "Invalid noteId format"
                ))
            }
        }
    }
}
