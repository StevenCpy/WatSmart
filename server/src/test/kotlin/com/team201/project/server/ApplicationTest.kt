package com.team201.project.server

import User
import com.team201.project.server.plugins.configureRouting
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
        // TODO: add mock for setupMongoDatabase() so it doesn't run during testing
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
            setBody(User(" ", "test", "test password"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("The username cannot be empty."))
    }

    @Test
    fun testInvalidRegistrationPassword() = testApplication {
        // TODO: add mock for setupMongoDatabase() so it doesn't run during testing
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
            setBody(User("test username", "test", "123"))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("The password should be more than 6 characters in length."))
    }
}
