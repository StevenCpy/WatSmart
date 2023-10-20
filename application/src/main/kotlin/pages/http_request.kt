package pages

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

// newsapi.org API
suspend fun http_request() : String {
    val URL = "https://newsapi.org/v2/top-headlines?country=ca&apiKey=bd1c597bb31f4cafb2e4da36d79aad48"

    val client = HttpClient(CIO)
        val response: HttpResponse = client.request(URL) {
            method = HttpMethod.Get
        }
    return(response.body())
}

// JSON parser
/*
fun parse_response(response : String) {

}
 */