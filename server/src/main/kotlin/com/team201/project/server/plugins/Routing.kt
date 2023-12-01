package com.team201.project.server.plugins

import Note
import NoteClient
import NoteResponse
import Task
import TaskClient
import TaskResponse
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
            if (userBody.password.length < 6) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    UserLoginRegistrationResponse(
                        false,
                        "The password should be more than 6 characters in length."
                    )
                )
                return@post
            }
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
            val noteBody = call.receive<NoteClient>()
            val newNote = Note(
                id = ObjectId().toHexString(),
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
            val noteId = call.parameters["noteId"]
            if (noteId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null, success = false,
                        error = "missing noteId"
                    )
                )
            }
            val noteBody = call.receive<NoteClient>()
            val collection = MongoSingleton.database.getCollection<Note>("notes")
            try {
                collection.updateOne(
                    Filters.eq("_id", ObjectId(noteId)),
                    Updates.combine(Updates.set("title", noteBody.title), Updates.set("content", noteBody.content)),
                    UpdateOptions().upsert(true)
                )
                call.respond(NoteResponse(noteId, true))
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

        // endpoint for retrieve all the notes of a user
        get("/notes") {
            val userName = call.request.queryParameters["username"]
            if (userName == null) {
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null, success = false,
                        error = "missing user name"
                    )
                )
                return@get
            }
            val collection = MongoSingleton.database.getCollection<Note>("notes")
            val notes = collection.find(Filters.eq("username", userName.trim())).toList()
            call.respond(HttpStatusCode.OK, notes)
        }

        // endpoint for retrieve a specific note.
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
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null,
                        success = false,
                        error = "Invalid noteId format"
                    )
                )
            }
        }

        // endpoint for deleting the node
        // assume safe client-side access
        delete("/notes/{noteId}") {
            val noteId = call.parameters["noteId"]
            if (noteId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null, success = false,
                        error = "missing noteId"
                    )
                )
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
                    call.respond(HttpStatusCode.NotFound, NoteResponse(noteId, false, "note not found"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest, NoteResponse(
                        noteId = null,
                        success = false,
                        error = "Invalid noteId format"
                    )
                )
            }
        }

        // create new task
        post("/tasks") {
            val taskBody = call.receive<TaskClient>()
            if (taskBody.deadline < System.currentTimeMillis() / 1000) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    TaskResponse(
                        null,
                        false,
                        "The task deadline cannot be in the past."
                    )
                )
                return@post
            }
            val newTask = Task(
                id = ObjectId().toHexString(),
                username = taskBody.username,
                title = taskBody.title,
                description = taskBody.description,
                deadline = taskBody.deadline,
                isFinished = taskBody.isFinished
            )
            val collection = MongoSingleton.database.getCollection<Task>("tasks")
            try {
                val res = collection.insertOne(newTask)
                call.respond(TaskResponse(res.insertedId?.asObjectId()?.value.toString(), true))
            } catch (e: MongoWriteException) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    TaskResponse(
                        null,
                        false,
                        e.message
                    )
                )
            }
        }

        // update task
        put("/tasks/{taskId}") {
            val taskId = call.parameters["taskId"]
            if (taskId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        null, false,
                        error = "missing taskId"
                    )
                )
            }
            val taskBody = call.receive<TaskClient>()
            val collection = MongoSingleton.database.getCollection<Task>("tasks")
            try {
                collection.updateOne(
                    Filters.eq("_id", ObjectId(taskId)),
                    Updates.combine(
                        Updates.set("title", taskBody.title),
                        Updates.set("description", taskBody.description),
                        Updates.set("deadline", taskBody.deadline),
                        Updates.set("isFinished", taskBody.isFinished)
                    ),
                    UpdateOptions().upsert(true)
                )
                call.respond(TaskResponse(taskId, true))
            } catch (e: MongoWriteException) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    TaskResponse(
                        null,
                        false,
                        e.message
                    )
                )
            }
        }

        // retrieve all tasks for user
        get("/tasks"){
            val userName = call.request.queryParameters["username"]
            if (userName == null) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        taskId = null, success = false,
                        error = "missing user name"
                    )
                )
                return@get
            }
            val collection = MongoSingleton.database.getCollection<Task>("tasks")
            val tasks = collection.find(Filters.eq("username", userName.trim())).toList()
            call.respond(HttpStatusCode.OK, tasks)
        }

        // retrieve single task by id
        get("/tasks/{taskId}") {
            val taskId = call.parameters["taskId"]
            if (taskId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        taskId = null, success = false,
                        error = "missing taskId"
                    )
                )
                return@get
            }
            try {
                val collection = MongoSingleton.database.getCollection<Task>("tasks")
                val task = collection.find(Filters.eq("_id", ObjectId(taskId))).firstOrNull()
                call.respond(HttpStatusCode.OK, task ?: return@get)
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        taskId = null,
                        success = false,
                        error = "Invalid taskId format"
                    )
                )
            }
        }

        // delete task by id
        delete("/tasks/{taskId}") {
            val taskId = call.parameters["taskId"]
            if (taskId == null) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        taskId = null, success = false,
                        error = "missing taskId"
                    )
                )
            }

            val collection = MongoSingleton.database.getCollection<Task>("tasks")
            try {
                val objectId = ObjectId(taskId)
                val queryFilter = Filters.and(
                    Filters.eq("_id", objectId)
                )

                val result = collection.deleteOne(queryFilter)
                if (result.deletedCount > 0) {
                    call.respond(HttpStatusCode.OK, TaskResponse(taskId, true))
                } else {
                    call.respond(HttpStatusCode.NotFound, TaskResponse(taskId, false, "task not found"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest, TaskResponse(
                        taskId = null,
                        success = false,
                        error = "Invalid taskId format"
                    )
                )
            }
        }
    }
}
