package pages

import Event
import EventDetails
import UWATERLOO_TOKEN
import UserState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import client
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import java.time.*

@Serializable
data class EventsListItem (
    var name: String,
    var startDate: String,
    var endDate: String?,
)

fun fetchImportantEvents(): List<Event>? {
    var eventResponse: List<Event>? = null
    runBlocking {
        launch {
            val url = "https://openapi.data.uwaterloo.ca/v3/ImportantDates"
            val apiResponse = client.get(url) {
                header("x-api-key", UWATERLOO_TOKEN)
            }
            eventResponse = apiResponse.body<List<Event>>()
        }
    }

    return eventResponse;
}

fun sortDetails(events: List<Event>): List<EventsListItem> {
    val eventsList: MutableList<EventsListItem> = mutableListOf();

    for (e in events) {
        val eventDate = LocalDate.parse(e.details[0].startDate.substring(0, 10));
        val today: LocalDate = LocalDate.now();

        if (eventDate > today) {
            eventsList.add(EventsListItem(e.name, e.details[0].startDate.substring(0, 10), e.details[0].endDate?.substring(0, 10)))
        }
    }

    return eventsList.sortedBy { it.startDate };
}

@Composable
fun linkButton () {
    val handler = LocalUriHandler.current;

    Button(
        onClick = { handler.openUri("https://uwaterloo.ca/registrar/important-dates/calendar") },
        colors = ButtonDefaults.buttonColors(backgroundColor = m3.colorScheme.tertiaryContainer)
    ) {
        Text("UWaterloo official calendar view", color=m3.colorScheme.onPrimaryContainer)
    }
    Spacer(modifier = Modifier.height(8.dp))
}

class EventsPage : Page() {
    override val pageName = "Events";

    private val eventsRaw = fetchImportantEvents();

    @Composable
    override fun display(userState: UserState) {
        var events = listOf<EventsListItem>();
        if (eventsRaw != null) {
            events = sortDetails(eventsRaw);
        }

        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.fillMaxHeight().weight(1f) then Modifier.verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                linkButton();

                for (e in events) {
                    var dateString = e.startDate;
                    if (!e.endDate.isNullOrBlank()) dateString += " ~ ${e.endDate}";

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
                            androidx.compose.material.Text(
                                text = e.name,
                                fontWeight = FontWeight.Bold,
                                color = m3.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            androidx.compose.material.Text(text = dateString, color = m3.colorScheme.onSecondaryContainer)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}