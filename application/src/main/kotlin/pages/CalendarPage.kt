package pages

import Task
import TaskClient
import TaskResponse
import UserState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import client
import daysOfWeek
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.*
import java.time.temporal.TemporalAdjusters
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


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

fun updateTask(
    taskId: String,
    task: TaskClient,
    openStatusDialog: MutableState<Boolean>,
    statusMessage: MutableState<String>
) {
    runBlocking {
        launch {
            try {
                val response: TaskResponse = client.put("http://localhost:8080/tasks/${taskId}") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        TaskClient(
                            task.username, task.title, task.description, task.deadline, task.isFinished
                        )
                    )
                }.body()
                if (response.success) {
                    statusMessage.value = "Successfully updated the task ${task.title}"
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

fun deleteTask(
    taskId: String, openStatusDialog: MutableState<Boolean>,
    statusMessage: MutableState<String>
) {
    runBlocking {
        launch {
            try {
                val response: TaskResponse = client.delete("http://localhost:8080/tasks/${taskId}").body()
                if (response.success) {
                    statusMessage.value = "Successfully deleted the task!"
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
fun CalendarItem(
    startDate: MutableState<LocalDate>,
    day: String,
    tasksList: MutableList<Task>,
    openCreateUpdateDialog: MutableState<Boolean>,
    selectedTask: MutableState<Task?>
) {
    val curStartOfWeek: LocalDate = startDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val curDate = curStartOfWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(daysOfWeek.indexOf(day) + 1)))
    Row(
        modifier = Modifier.padding(bottom = 10.dp, top = 10.dp)
    ) {
        Text(
            "$day\n$curDate",
            color = if (startDate.value.dayOfWeek.value == daysOfWeek.indexOf(day) + 1 && startDate.value.isEqual(
                    LocalDate.now()
                )
            ) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface,

            modifier = Modifier.padding(end = 5.dp).width(100.dp)
        )
        Column {
            for (task in tasksList) {
                if (task.deadline in curDate.atTime(0, 0).toEpochSecond(ZoneOffset.of("-05:00"))..curDate.atTime(23, 59)
                        .toEpochSecond(ZoneOffset.of("-05:00"))
                ) {
                    TaskItem(task, openCreateUpdateDialog, selectedTask)
                }
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, openCreateUpdateDialog: MutableState<Boolean>, selectedTask: MutableState<Task?>) {
    Card(
        modifier = Modifier
            .padding(1.dp)
            .fillMaxWidth()
            .clickable {
                openCreateUpdateDialog.value = true
                selectedTask.value = task
            },
        elevation = 4.dp,
        backgroundColor = m3.colorScheme.tertiaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = task.title,
                fontWeight = FontWeight.Bold,
                color = m3.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            if (task.isFinished) {
                Text(
                    text = "Completed",
                    color = m3.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(end = 5.dp)
                )
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Checkmark",
                    modifier = Modifier.size(16.dp),
                    tint = m3.colorScheme.onTertiaryContainer
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun DateDropdown(
    monthOfDates: MutableList<LocalDate>,
    expandedDropdown: MutableState<Boolean>,
    selectedDate: MutableState<LocalDate>
) {
    DropdownMenu(
        expanded = expandedDropdown.value,
        onDismissRequest = { expandedDropdown.value = false },
    ) {
        for (date in monthOfDates) {
            DropdownMenuItem(
                onClick = {
                    selectedDate.value = date
                    expandedDropdown.value = false
                }
            ) {
                Text(date.toString())
            }
        }
    }
}

@Composable
fun StatusDialog(openStatusDialog: MutableState<Boolean>, statusMessage: MutableState<String>) {
    AlertDialog(
        onDismissRequest = {
            openStatusDialog.value = false
        },
        title = { Text("Status", color = m3.colorScheme.onBackground) },
        text = {
            Column {
                Text(statusMessage.value, color = m3.colorScheme.onBackground)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    openStatusDialog.value = false
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = m3.colorScheme.primaryContainer),
            ) {
                Text("OK", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        backgroundColor = m3.colorScheme.background
    )
}

@Composable
fun CreateUpdateTaskDialog(
    openCreateUpdateDialog: MutableState<Boolean>,
    startDate: MutableState<LocalDate>,
    onCreateTask: (String, String, Long) -> Unit,
    onUpdateTask: (String, String, String, Long, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    selectedTask: MutableState<Task?>
) {
    // TODO: this dialog isn't affected by dark mode, fix in another commit
    val updateMode = selectedTask.value != null

    var title by remember { mutableStateOf(selectedTask.value?.title.orEmpty()) }
    var description by remember { mutableStateOf(selectedTask.value?.description.orEmpty()) }
    var isFinished by remember { mutableStateOf(selectedTask.value?.isFinished) }
    val selectedDate = remember {
        mutableStateOf(
            if (updateMode) Instant.ofEpochSecond(selectedTask.value?.deadline!!).atZone(ZoneOffset.of("-05:00"))
                .toLocalDate() else startDate.value
        )
    }

    val expandedDropdown = remember { mutableStateOf(false) }

    val unixTime = selectedDate.value.atTime(23, 59).toEpochSecond(ZoneOffset.of("-05:00"))

    val monthOfDates = mutableListOf(startDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)))
    for (date in 1..30) {
        monthOfDates.add(
            startDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusDays(date.toLong())
        )
    }
    AlertDialog(
        onDismissRequest = {
            openCreateUpdateDialog.value = false
            selectedTask.value = null
        },
        title = {
            Text(
                if (updateMode) "Update task" else "Create task",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = m3.colorScheme.onBackground
            )
        },
        text = {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.padding(top = 75.dp)
            ) {
                Column(modifier = Modifier.padding(end = 20.dp)) {
                    TextField(
                        label = {
                            Text("Task name", color = m3.colorScheme.onBackground)
                        },
                        value = title,
                        placeholder = { Text("Enter name", color = m3.colorScheme.onBackground) },
                        onValueChange = {
                            title = it
                        },
                        colors = TextFieldDefaults.textFieldColors(textColor = m3.colorScheme.onBackground)
                    )
                    TextField(
                        label = {
                            Text("Task description", color = m3.colorScheme.onBackground)
                        },
                        value = description,
                        placeholder = { Text("Enter description", color = m3.colorScheme.onBackground) },
                        onValueChange = {
                            description = it
                        },
                        colors = TextFieldDefaults.textFieldColors(textColor = m3.colorScheme.onBackground)
                    )

                    // We assume that when the user creates a task, it's not necessary to toggle task completion
                    // e.g. assumption that new tasks are not finished
                    if (updateMode) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Task completed?", color = m3.colorScheme.onBackground)
                            Checkbox(
                                checked = isFinished == true,
                                colors = CheckboxDefaults.colors(
                                    uncheckedColor = m3.colorScheme.onBackground,
                                    checkedColor = m3.colorScheme.onPrimaryContainer,
                                    checkmarkColor = m3.colorScheme.primaryContainer
                                ),
                                onCheckedChange = {
                                    isFinished = it
                                }
                            )
                        }
                    }
                }
                Column {
                    OutlinedButton(
                        onClick = { expandedDropdown.value = true },
                        modifier = Modifier.padding(bottom = 10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = m3.colorScheme.primaryContainer,
                            contentColor = m3.colorScheme.onPrimaryContainer
                        ),
                    ) {
                        // TODO: a clearer message for both create/update task
                        Text("Select deadline date")
                    }
                    Text(
                        selectedDate.value.toString(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = m3.colorScheme.onBackground
                    )
                    DateDropdown(monthOfDates, expandedDropdown, selectedDate)
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer,
                    disabledBackgroundColor = Color.Gray
                ),
                enabled = title.trim().isNotEmpty() && description.trim().isNotEmpty(),
                onClick = {
                    if (updateMode) {
                        onUpdateTask(selectedTask.value!!.id, title, description, unixTime, isFinished!!)
                    } else {
                        onCreateTask(title, description, unixTime)
                    }
                    openCreateUpdateDialog.value = false
                    selectedTask.value = null
                }) {
                Text(if (updateMode) "Update" else "Create", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        dismissButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer
                ),
                onClick = {
                    openCreateUpdateDialog.value = false
                    selectedTask.value = null
                }) {
                Text("Cancel", color = m3.colorScheme.onPrimaryContainer)
            }
            if (updateMode) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = m3.colorScheme.errorContainer
                    ),
                    onClick = {
                        onDeleteTask(selectedTask.value!!.id)
                        openCreateUpdateDialog.value = false
                        selectedTask.value = null
                    }) {
                    Text("Delete", color = m3.colorScheme.error)
                }
            }
        },
        backgroundColor = m3.colorScheme.background,
    )
}

class CalendarPage : Page() {
    override val pageName = "Weekly Calendar"

    @Composable
    override fun display(userState: UserState) {
        val startDate: MutableState<LocalDate> = remember { mutableStateOf(LocalDate.now()) }

        val openCreateUpdateDialog = remember { mutableStateOf(false) }
        val openStatusDialog = remember { mutableStateOf(false) }
        val statusMessage = remember { mutableStateOf("") }
        var tasksList = remember { mutableListOf<Task>() }
        val selectedTask = remember { mutableStateOf<Task?>(null) }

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

        fun onUpdateTask(taskId: String, title: String, description: String, unixTime: Long, isFinished: Boolean) {
            updateTask(
                taskId, TaskClient(
                    userState.currentUser, title, description, unixTime, isFinished
                ), openStatusDialog, statusMessage
            )
        }

        fun onDeleteTask(taskId: String) {
            deleteTask(
                taskId, openStatusDialog, statusMessage
            )
        }

        if (openCreateUpdateDialog.value) {
            CreateUpdateTaskDialog(
                openCreateUpdateDialog,
                startDate,
                ::onCreateTask,
                ::onUpdateTask,
                ::onDeleteTask,
                selectedTask
            )
        }

        if (openStatusDialog.value) {
            StatusDialog(openStatusDialog, statusMessage)
        }

        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.fillMaxHeight().weight(1f) then Modifier.verticalScroll(rememberScrollState())
                    .padding(end = 25.dp),
            ) {
                for (day in daysOfWeek) {
                    CalendarItem(startDate, day, tasksList, openCreateUpdateDialog, selectedTask)
                }
            }
            Column(
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = m3.colorScheme.primaryContainer,
                        contentColor = m3.colorScheme.onPrimaryContainer
                    ),
                    onClick = {
                        startDate.value = startDate.value.minusWeeks(1)
                    },
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        modifier = Modifier.size(25.dp)
                    )
                }
                OutlinedButton(
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = m3.colorScheme.primaryContainer,
                        contentColor = m3.colorScheme.onPrimaryContainer
                    ),
                    onClick = {
                        startDate.value = startDate.value.plusWeeks(1)
                    },
                ) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next", modifier = Modifier.size(25.dp))
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(
                    modifier = Modifier.size(65.dp),
                    onClick = { openCreateUpdateDialog.value = true },
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = m3.colorScheme.primaryContainer,
                        contentColor = m3.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(25.dp))
                }
            }
        }
    }
}