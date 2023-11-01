package com.team201.project.server

import Note
import NoteResponse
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
    }
}
