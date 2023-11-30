package pages

import NewsArticle
import Task
import UserState
import WEATHER_TOKEN
import Weather
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import client
import io.ktor.http.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.*

val m3 = androidx.compose.material3.MaterialTheme;

fun fetchWeather(): Weather? {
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
        elevation = 4.dp,
        backgroundColor = m3.colorScheme.tertiaryContainer,
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            Text(text = "Waterloo", style = MaterialTheme.typography.h5, color = m3.colorScheme.secondary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Temperature: ${weather.current.temp_c}°C", style = MaterialTheme.typography.body1, color = m3.colorScheme.onSecondaryContainer)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Description: ${weather.current.condition.text}", style = MaterialTheme.typography.body1, color = m3.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
fun MainPageNewsComponent(articleList: List<NewsArticle>) {
    val handler = LocalUriHandler.current
    Box(
        modifier = Modifier.fillMaxWidth().fillMaxHeight().border(BorderStroke(5.dp, m3.colorScheme.background))
            .background(color = m3.colorScheme.tertiaryContainer).padding(10.dp) then Modifier.verticalScroll(
            rememberScrollState()
        )
    ) {
        Text(
            "News",
            modifier = Modifier.fillMaxWidth().padding(5.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.h5,
            color = m3.colorScheme.primary
        )
        Column {
            Spacer(modifier = Modifier.height(40.dp))
            for (i in 0..3) {
                val article = articleList[i];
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
        }
    }
}

@Composable
fun MainPageCalendarComponent(tasksList: List<Task>) {
    val today: Date = Date()

    Box(
        modifier = Modifier.fillMaxWidth(0.5F).fillMaxHeight().border(BorderStroke(5.dp, m3.colorScheme.background))
            .background(color = m3.colorScheme.tertiaryContainer).padding(10.dp) then Modifier.verticalScroll(rememberScrollState())
    ) {
        Text(
            "To-do",
            modifier = Modifier.fillMaxWidth().padding(5.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.h5,
            color = m3.colorScheme.primary
        )
        Column {
            Spacer(modifier = Modifier.height(40.dp))
            var i = 0;
            var taskCounter = 0;
            while (taskCounter < 5) {
                if (tasksList.size <= i) return;

                val task = tasksList[i];
                val taskDate = Date(task.deadline * 1000);

                i++;
                if (taskDate < today) continue;
                taskCounter++;

                Card(
                    modifier = Modifier
                        .padding(1.dp)
                        .fillMaxWidth(),
                    elevation = 4.dp,
                    backgroundColor = m3.colorScheme.secondaryContainer,
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(text = task.title, style = MaterialTheme.typography.body1, color = m3.colorScheme.onSecondaryContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Deadline: ${SimpleDateFormat("yyyy-MM-dd").format(Date(task.deadline * 1000))}", style = MaterialTheme.typography.body1, color = m3.colorScheme.onSecondaryContainer)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

class MainPage : Page() {
    override val pageName = "Main"

    private val weather = fetchWeather()
    private val newsList = fetchNews()
    private var tasksList = listOf<Task>();

    @Composable
    override fun display(userState: UserState) {
        runBlocking {
            launch {
                tasksList = client.get("http://localhost:8080/tasks") {
                    url {
                        parameters.append("username", userState.currentUser)
                    }
                    contentType(ContentType.Application.Json)
                }.body<List<Task>>().sortedBy { it.deadline }
            }
        }

        Column {
            Spacer(modifier = Modifier.height(25.dp))
            Row(modifier = Modifier.height(150.dp)) {
                if (weather != null) {
                    WeatherSection(weather)
                }
            }
            Row(modifier = Modifier.fillMaxHeight()) {
                MainPageCalendarComponent(tasksList)
                if (newsList != null) {
                    MainPageNewsComponent(newsList)
                }
            }
        }
    }
}