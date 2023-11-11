package com.team201.project.server

import Note
import NoteResponse
import Task
import TaskResponse
import UserLogin
import UserRegistration
import com.team201.project.server.plugins.configureRouting
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {
    @Test
    fun testServerRunning() = testApplication {
        application {
            configureRouting()
        }
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello World!", response.bodyAsText())
    }

    @Test
    fun testInvalidRegistrationUsername() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/register") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(UserRegistration(" ", "test", "test password"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("The username cannot be empty."))
    }

    @Test
    fun testInvalidRegistrationPassword() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/register") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(UserRegistration("test username", "test", "123"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("The password should be more than 6 characters in length."))
    }

    @Test
    fun testSuccessfulLogin() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        // login with valid username & password
        val response = client.post("/login") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(UserLogin("johnDoe", "securepassword"))
        }
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("success"))
    }

    @Test
    fun testUnsuccessfulLogin() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/login") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(UserLogin("gg", "sd"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Incorrect username or password"))
    }

    @Test
    fun testUnsuccessfulNoteCreationMissingUsername() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note(" ", "some title", "some content"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("You need to be authenticated to create/update notes"))
    }

    @Test
    fun testUnsuccessfulNoteCreationMissingTitle() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note("test", "", "some content"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("A title is required for a note"))
    }

    @Test
    fun testSuccessfulNoteCreation() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note("johnDoe", "some title", "some content"))
        }
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun testSuccessfulNoteUpdate() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        // create a note
        val createResponse = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note("johnDoe", "some title", "some content"))
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)
        assertTrue(createResponse.body<NoteResponse>().noteId != null)

        // update the note
        val updateResponse = client.put("/notes/${createResponse.body<NoteResponse>().noteId}") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note("johnDoe", "some updated title", "some updated content"))
        }
        assertEquals(HttpStatusCode.OK, updateResponse.status)
        assertTrue(updateResponse.body<NoteResponse>().success)

        // delete note
        val testNoteId = createResponse.body<NoteResponse>().noteId
        val deleteResponse = client.delete("/notes/$testNoteId")
        assertEquals(HttpStatusCode.OK, deleteResponse.status)
        assertTrue(deleteResponse.body<NoteResponse>().success)
    }

    @Test
    fun testUserNoteRetrieve() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val testUserName = "ls"
        val testNoteTitle = "teacher's archive"
        val testNoteContent = "Do not despair"
        val noteIds = mutableListOf<String>()

        // Create two notes for the user
        repeat(2) {
            val createResponse = client.post("/notes") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                setBody(Note(testUserName, testNoteTitle, testNoteContent))
            }
            assertEquals(HttpStatusCode.OK, createResponse.status)
            val noteResponse = createResponse.body<NoteResponse>()
            assertNotNull(noteResponse.noteId)
            noteIds.add(noteResponse.noteId!!)
        }

        // retrieve notes
        val retrieveResponse = client.get("/notes?userName=$testUserName") {
            accept(ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.OK, retrieveResponse.status)
        val notes = retrieveResponse.body<List<Note>>()
        assertTrue(notes.size >= 2)

        // Delete the test entries
        noteIds.forEach { testNoteId ->
            val deleteResponse = client.delete("/notes/$testNoteId") {
                accept(ContentType.Application.Json)
            }
            assertEquals(HttpStatusCode.OK, deleteResponse.status, "Failed to delete note with ID: $testNoteId")
            val deleteNoteResponse = deleteResponse.body<NoteResponse>()
            assertTrue(deleteNoteResponse.success, "Delete operation was not successful for note with ID: $testNoteId")
        }
    }

    @Test
    fun testSuccessfulNoteRetrieve() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        // create a note
        val testUserName = "Umm"
        val testNoteTitle = "teacher's archive"
        val testNoteContent = "Do not despair"
        val createResponse = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note(testUserName, testNoteTitle, testNoteContent))
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)
        assertTrue(createResponse.body<NoteResponse>().noteId != null)

        // test retrieve
        val testNoteId = createResponse.body<NoteResponse>().noteId
        val retrieveResponse = client.get("/notes/$testNoteId") {
            accept(ContentType.Application.Json)
        }
        val retrieveUser = retrieveResponse.body<Note>().username
        assertEquals(HttpStatusCode.OK, retrieveResponse.status)
        assertEquals(retrieveUser, testUserName)

        // delete testUser
        val deleteResponse = client.delete("/notes/$testNoteId")
        assertEquals(HttpStatusCode.OK, deleteResponse.status)
        assertTrue(deleteResponse.body<NoteResponse>().success)
    }

    @Test
    fun testUnsuccessfulNoteRetrieve() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        // create a note
        val testUserName = "oppenheimer"
        val testNoteTitle = "New Mexico"
        val testNoteContent = "I am become death, destroyer of the world"
        val createResponse = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note(testUserName, testNoteTitle, testNoteContent))
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)
        assertTrue(createResponse.body<NoteResponse>().noteId != null)
        val testNoteId = createResponse.body<NoteResponse>().noteId

        // test not found access
        val randomID = "6542ad8545269b76f2eb2000"
        val notFoundResponse = client.get("/notes/$randomID") {
            accept(ContentType.Application.Json)
        }
        assertNull(notFoundResponse.bodyAsText().ifBlank { null })

        // test missing id
        val missingResponse = client.get("/notes") {
            accept(ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.BadRequest, missingResponse.status)
        assertTrue(!missingResponse.body<NoteResponse>().success)

        // test incorrect id
        val incorrectId = "zzzzzzzzzz"
        val incorrectIdResponse = client.get("/notes/$incorrectId") {
            accept(ContentType.Application.Json)
            contentType(ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.BadRequest, incorrectIdResponse.status)
        assertTrue(!incorrectIdResponse.body<NoteResponse>().success)

        // delete test entry
        val deleteResponse = client.delete("/notes/$testNoteId")
        assertEquals(HttpStatusCode.OK, deleteResponse.status, "hereeeeeeeee")
        assertTrue(deleteResponse.body<NoteResponse>().success)
    }

    @Test
    fun testDeleteNote() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        // create a note
        val testUserName = "TwinLannister"
        val testNoteTitle = "Casterly Rock"
        val testNoteContent = "????"
        val createResponse = client.post("/notes") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Note(testUserName, testNoteTitle, testNoteContent))
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)
        assertTrue(createResponse.body<NoteResponse>().noteId != null)
        val testNoteId = createResponse.body<NoteResponse>().noteId

        // not found
        val randomID = "6542ad8545269b76f2eb2000"
        val notFoundResponse = client.delete("/notes/$randomID") {}
        assertEquals(HttpStatusCode.NotFound, notFoundResponse.status)
        assertTrue(!notFoundResponse.body<NoteResponse>().success)

        // test incorrect id
        val incorrectId = "afoihoah"
        val incorrectIdResponse = client.delete("/notes/$incorrectId") {
            accept(ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.BadRequest, incorrectIdResponse.status)
        assertTrue(!incorrectIdResponse.body<NoteResponse>().success)

        // delete
        val deleteResponse = client.delete("/notes/$testNoteId")
        assertEquals(HttpStatusCode.OK, deleteResponse.status)
        assertTrue(deleteResponse.body<NoteResponse>().success)
    }

    @Test
    fun testCreateTaskWithInvalidDeadline() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Task("test", "task title", "task description", System.currentTimeMillis() / 1000 - 1, false))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("The task deadline cannot be in the past"))
    }

    @Test
    fun testCreateTask() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Task("test", "task title", "task description", System.currentTimeMillis() / 1000 + 100, false))
        }
        assertEquals(HttpStatusCode.OK, response.status)
        // TODO: get task and confirm the title/description matches after get endpoint is done
        // TODO: delete task after delete endpoint is done
    }

    @Test
    fun testUpdateTask() = testApplication {
        application {
            module() // Assuming module() sets up your routing
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val createResponse = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Task("test", "task title", "task description", System.currentTimeMillis() / 1000 + 100, false))
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)

        val updateResponse = client.put("/tasks/${createResponse.body<TaskResponse>().taskId}") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(Task("test", "updated title", "updated description", System.currentTimeMillis() / 1000 + 100, true))
        }
        assertEquals(HttpStatusCode.OK, updateResponse.status)
        // TODO: get task and confirm the title/description matches after get endpoint is done
        // TODO: delete task after delete endpoint is done
    }
}
