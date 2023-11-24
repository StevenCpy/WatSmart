package pages

import NEWS_TOKEN
import NewsArticle
import NewsResponse
import UserState
import androidx.compose.foundation.*
import androidx.compose.material.Text
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun fetchNews(): List<NewsArticle>? {
    var newsResponse: List<NewsArticle>? = null
    runBlocking {
        launch {
            val url = "https://newsapi.org/v2/top-headlines?country=ca&apiKey=$NEWS_TOKEN"
            newsResponse = client.get(url).body<NewsResponse>().articles
        }
    }
    return newsResponse
}

@Composable
fun NewsItem(article: NewsArticle) {
    val handler = LocalUriHandler.current
    Box(
        modifier = Modifier.fillMaxWidth().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = article.title, fontWeight = FontWeight.Bold)
            if (!article.description.isNullOrBlank()) {
                Text(text = article.description!!)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    // Open the article in a browser
                    handler.openUri(article.url)
                }
            ) {
                Text("Read More")
            }
        }
    }
}

class NewsPage : Page() {
    override val pageName = "News"

    private val newsList = fetchNews()

    @Composable
    override fun display(userState: UserState) {
        Column(
            modifier = Modifier.fillMaxSize() then Modifier.verticalScroll(rememberScrollState())
        ) {
            if (newsList != null) {
                for (article in newsList) {
                    NewsItem(article)
                }
            }
        }
    }
}
