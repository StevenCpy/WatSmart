package pages

import NEWS_TOKEN
import androidx.compose.foundation.*
import androidx.compose.material.Text
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import com.google.gson.Gson
import java.awt.Desktop
import java.net.URI

data class NewsArticle (
    var title : String,
    var description : String,
    var url : String,
)

data class NewsResponse(
    val articles : List<NewsArticle>
)

fun fetchNews() : Response {
    val client = OkHttpClient()
    val url = "https://newsapi.org/v2/top-headlines?country=ca&apiKey=$NEWS_TOKEN"
    val request = Request.Builder().url(url).build()
    return client.newCall(request).execute()
}

fun parseNewsResponse(response: Response) : List<NewsArticle> {
    val json = response.body?.string()
    val newsResponse = Gson().fromJson(json, NewsResponse::class.java)
    return newsResponse.articles
}

@Composable
fun NewsItem(article: NewsArticle) {
    Box(modifier = Modifier.fillMaxWidth().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = article.title, fontWeight = FontWeight.Bold)
            if (!article.description.isNullOrBlank()) {
                Text(text = article.description)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    // Open the article in a browser
                    val uri = URI(article.url)
                    Desktop.getDesktop().browse(uri)
                }
            ) {
                Text("Read More")
            }
        }
    }
}

class NewsPage : Page() {
    override val pageName = "News"

    val response = fetchNews()
    val newsList = parseNewsResponse(response)

    @Composable
    override fun display() {
        Column(
            modifier = Modifier.fillMaxSize() then Modifier.verticalScroll(rememberScrollState())
        ) {
            for (article in newsList) {
                NewsItem(article)
            }
        }
    }
}
