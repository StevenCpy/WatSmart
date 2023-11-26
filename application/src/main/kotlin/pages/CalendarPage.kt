package pages

import Task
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

fun createTask(task: TaskClient, openStatusDialog: MutableState<Boolean>, statusMessage: MutableState<String>) {
    runBlocking {
        launch {
            try {
                val response: TaskResponse = client.post("http://localhost:8080/tasks") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        TaskClient(
                            task.username, task.title, task.description, task.deadline, task.isFinished
                        )
                    )
                }.body()
                if (response.success) {
                    statusMessage.value = "Successfully created the task ${task.title}"
                } else {
                    statusMessage.value = response.error.toString()
                }
                openStatusDialog.value = true
            } catch (e: Exception) {
                statusMessage.value = e.message.toString()
                openStatusDialog.value = true
            }
        }
    }
}

@Composable
fun CalendarItem(userState: UserState, today: LocalDate, day: String, tasksList: MutableList<Task>) {
    val curStartOfWeek: LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val curDate = curStartOfWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(daysOfWeek.indexOf(day) + 1)))

    Text(
        "$day ($curDate)",
        color = if (today.dayOfWeek.value == daysOfWeek.indexOf(day) + 1) Color(userState.textColorBold) else Color(userState.textColor),
        modifier = Modifier.padding(top = 25.dp, bottom = 25.dp)
    )
    Column {
        for (task in tasksList) {
            if (task.deadline in curDate.atTime(0, 0).toEpochSecond(ZoneOffset.of("-05:00"))..curDate.atTime(23, 59)
                    .toEpochSecond(ZoneOffset.of("-05:00"))
            ) {
                TaskItem(userState, task.title)
            }
        }
    }
}

@Composable
fun TaskItem(userState: UserState, title: String) {
    Text(title, color = Color(userState.textColor))
}

@Composable
fun StatusDialog(openStatusDialog: MutableState<Boolean>, statusMessage: MutableState<String>) {
    AlertDialog(
        onDismissRequest = {
            openStatusDialog.value = false
        },
        title = { Text("Status") },
        text = {
            Column {
                Text(statusMessage.value)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    openStatusDialog.value = false
                }) {
                Text("OK")
            }
        }
    )
}

@Composable
fun AddNewTaskDialog(
    openCreateDialog: MutableState<Boolean>,
    today: LocalDate,
    onCreateTask: (String, String, Long) -> Unit
) {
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
            openCreateDialog.value = false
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
                ClickableText(
                    AnnotatedString("Select a deadline for the task (end of day)"),
                    onClick = { expandedDropdown = true })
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
                    onCreateTask(title, description, unixTime)
                    openCreateDialog.value = false
                }) {
                Text("Create")
            }
        },
        dismissButton = {
            Button(
                onClick = { openCreateDialog.value = false }) {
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
        val openCreateDialog = remember { mutableStateOf(false) }
        val openStatusDialog = remember { mutableStateOf(false) }
        val statusMessage = remember { mutableStateOf("") }
        var tasksList = remember { mutableListOf<Task>() }

        runBlocking {
            launch {
                try {
                    tasksList = client.get("http://localhost:8080/tasks") {
                        url {
                            parameters.append("username", userState.currentUser)
                        }
                        contentType(ContentType.Application.Json)
                    }.body()
                } catch (e: Exception) {
                    tasksList.clear()
                }
            }
        }

        fun onCreateTask(title: String, description: String, unixTime: Long) {
            createTask(
                TaskClient(
                    userState.currentUser, title, description, unixTime, false
                ), openStatusDialog, statusMessage
            )
        }

        if (openCreateDialog.value) {
            AddNewTaskDialog(openCreateDialog, today, ::onCreateTask)
        }

        if (openStatusDialog.value) {
            StatusDialog(openStatusDialog, statusMessage)
        }

        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.fillMaxHeight().weight(1f) then Modifier.verticalScroll(rememberScrollState()),
            ) {
                for (day in daysOfWeek) {
                    CalendarItem(userState, today, day, tasksList)
                }
            }
            Button(onClick = { openCreateDialog.value = true }) {
                Text("+ Create task")
            }
        }
    }
}