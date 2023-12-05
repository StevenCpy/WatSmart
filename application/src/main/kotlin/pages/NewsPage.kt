package pages

import NEWS_TOKEN
import NewsArticle
import NewsResponse
import UserState
import androidx.compose.foundation.*
import androidx.compose.material.Text
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
            newsResponse = try {
                val url = "https://newsapi.org/v2/top-headlines?country=ca&apiKey=$NEWS_TOKEN"
                client.get(url).body<NewsResponse>().articles
            } catch(ex: Exception) {
                null
            }
        }
    }
    return newsResponse
}

@Composable
fun NewsItem(article: NewsArticle) {
    val handler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .padding(1.dp)
            .fillMaxWidth(),
        elevation = 4.dp,
        backgroundColor = m3.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = article.title,
                fontWeight = FontWeight.Bold,
                color = m3.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (!article.description.isNullOrBlank()) {
                Text(text = article.description!!, color = m3.colorScheme.onSecondaryContainer)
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
    Spacer(modifier = Modifier.height(8.dp))
}

class NewsPage : Page() {
    override val pageName = "News"

    private val newsList = fetchNews()

    @Composable
    override fun display(userState: UserState) {
        Column(
            modifier = Modifier.fillMaxSize() then Modifier.verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            if (newsList != null) {
                for (article in newsList) {
                    NewsItem(article)
                }
            }
        }
    }
}