package pages

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

// newsapi.org API
fun http_request() : String {
    val URL = "https://newsapi.org/v2/top-headlines?country=ca&apiKey=bd1c597bb31f4cafb2e4da36d79aad48"

    val client = HttpClient.newBuilder().build()
    val request = HttpRequest.newBuilder()
        .uri(URI.create(URL))
        .build()
    val response = client.send(request, HttpResponse.BodyHandlers.ofString())
    return(response.body())
}

// JSON parser
/*
fun parse_response(response : String) {

}
 */