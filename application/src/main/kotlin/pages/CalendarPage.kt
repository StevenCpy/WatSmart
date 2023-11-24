package pages

import TaskClient
import TaskResponse
import UserState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import client
import daysOfWeek
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.TemporalAdjusters
@Composable
fun CalendarItem(today: LocalDate, day: String) {
    val curStartOfWeek: LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    val expandedDay = if (day == "Monday") {
        "$day ($curStartOfWeek)"
    } else {
        "$day (${curStartOfWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(daysOfWeek.indexOf(day) + 1)))})"
    }
    if (today.dayOfWeek.value == daysOfWeek.indexOf(day) + 1) {
        Text(expandedDay, color = Color.Cyan, modifier = Modifier.padding(top = 25.dp, bottom = 25.dp))
    } else {
        Text(expandedDay, color = Color.White, modifier = Modifier.padding(top = 25.dp, bottom = 25.dp))
    }
}

@Composable
fun dialogAddNewTask(userState : UserState, openDialog: MutableState<Boolean>, today: LocalDate) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(today) }
    var expandedDropdown by remember { mutableStateOf(false) }

    val unixTime = selectedDate.atTime(23, 59).toEpochSecond(ZoneOffset.of("-05:00"))

    val monthOfDates = mutableListOf(today)
    for (date in 1..30) {
        monthOfDates.add(today.plusDays(date.toLong()))
    }
    AlertDialog(
        onDismissRequest = {
            openDialog.value = false
        },
        title = { Text("Create new task") },
        text = {
            Column {
                TextField(
                    value = title,
                    placeholder = { Text("Enter title of new task") },
                    onValueChange = {
                        title = it
                    }
                )
                TextField(
                    value = description,
                    placeholder = { Text("Enter description of new task") },
                    onValueChange = {
                        description = it
                    }
                )
                ClickableText(AnnotatedString("Select a deadline for the task (end of day)"), onClick = { expandedDropdown = true })
                Text(selectedDate.toString())
                DropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                ) {
                    for (date in monthOfDates) {
                        DropdownMenuItem(
                            onClick = {
                                selectedDate = date
                                expandedDropdown = false
                            }
                        ) {
                            Text(date.toString())
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty() && description.trim().isNotEmpty(),
                onClick = {
                    runBlocking {
                        launch {
                            val response: TaskResponse = client.post("http://localhost:8080/tasks") {
                                contentType(ContentType.Application.Json)
                                setBody(
                                    TaskClient(
                                        userState.currentUser, title, description, unixTime, false
                                    )
                                )
                            }.body()
                        }
                    }
                    openDialog.value = false
                }) {
                Text("Create")
            }
        },
        dismissButton = {
            Button(
                onClick = { openDialog.value = false }) {
                Text("Cancel")
            }
        }
    )
}

class CalendarPage : Page() {
    override val pageName = "Weekly Calendar"

    private val today: LocalDate = LocalDate.now()

    @Composable
    override fun display(userState: UserState) {
        val openDialog = remember { mutableStateOf(false) }

        if (openDialog.value) {
            dialogAddNewTask(userState, openDialog, today)
        }

        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.fillMaxHeight().weight(1f) then Modifier.verticalScroll(rememberScrollState()),
            ) {
                for (day in daysOfWeek) {
                    CalendarItem(today, day)
                }
            }
            Button(onClick = { openDialog.value = true }) {
                Text("+ Create task")
            }
        }
    }
}