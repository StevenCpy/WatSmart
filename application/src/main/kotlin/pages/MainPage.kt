package pages

import NewsArticle
import NewsResponse
import WEATHER_TOKEN
import Weather
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

fun fetchWeather() : Weather? {
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
    }

    var weatherResponse: Weather? = null
    runBlocking {
        launch {
            val url = "https://api.weatherapi.com/v1/current.json?key=$WEATHER_TOKEN&q=waterloo"
            weatherResponse = client.get(url).body<Weather>()
        }
    }

    return weatherResponse
}

@Composable
fun WeatherSection(weather: Weather) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(text = "Waterloo", style = MaterialTheme.typography.h5)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Temperature: ${weather.current.temp_c}°C", style = MaterialTheme.typography.body1)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Description: ${weather.current.condition.text}", style = MaterialTheme.typography.body1)
        }
    }
}

@Composable
fun MainPageNewsComponent(article: NewsArticle) {
    val handler = LocalUriHandler.current
    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
        Text(
            "News",
            modifier = Modifier.fillMaxWidth().padding(5.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.h5
        )
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(25.dp))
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

class MainPage : Page() {
    override val pageName = "Main"

    private val weather = fetchWeather()
    private val newsList = fetchNews()

    @Composable
    override fun display() {
        Column {
            Row {
                Text("Welcome to $pageName page!", fontSize = 40.sp, color=Color.White)
            }
            Spacer(modifier = Modifier.size(10.dp))
            Row(modifier = Modifier.height(200.dp)) {
                if (weather != null) {
                    WeatherSection(weather)
                }
            }
            Row(modifier = Modifier.height(200.dp)) {
                Box(modifier = Modifier.fillMaxWidth(0.5F).fillMaxHeight().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
                    Text("Calendar", modifier = Modifier.fillMaxWidth().padding(5.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
                if (newsList != null) {
                    MainPageNewsComponent(newsList[0])
                }
            }
        }
    }
}