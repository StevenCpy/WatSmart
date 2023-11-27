package pages

import Task
import TaskClient
import TaskResponse
import UserState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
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
    today: LocalDate,
    day: String,
    tasksList: MutableList<Task>,
    openCreateUpdateDialog: MutableState<Boolean>,
    selectedTask: MutableState<Task?>
) {
    val curStartOfWeek: LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val curDate = curStartOfWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(daysOfWeek.indexOf(day) + 1)))

    Text(
        "$day ($curDate)",
        color = if (today.dayOfWeek.value == daysOfWeek.indexOf(day) + 1) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurface,

        modifier = Modifier.padding(top = 25.dp, bottom = 25.dp)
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

@Composable
fun TaskItem(task: Task, openCreateUpdateDialog: MutableState<Boolean>, selectedTask: MutableState<Task?>) {
    OutlinedButton(onClick = {
        openCreateUpdateDialog.value = true
        selectedTask.value = task
    }) {
        Text(task.title)
        if (task.isFinished) {
            Icon(Icons.Default.Check, contentDescription = "Checkmark", modifier = Modifier.size(16.dp))
        }
    }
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
fun CreateUpdateTaskDialog(
    openCreateUpdateDialog: MutableState<Boolean>,
    today: LocalDate,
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
                .toLocalDate() else today
        )
    }

    val expandedDropdown = remember { mutableStateOf(false) }

    val unixTime = selectedDate.value.atTime(23, 59).toEpochSecond(ZoneOffset.of("-05:00"))

    val monthOfDates = mutableListOf(today)
    for (date in 1..30) {
        monthOfDates.add(today.plusDays(date.toLong()))
    }
    AlertDialog(
        onDismissRequest = {
            openCreateUpdateDialog.value = false
            selectedTask.value = null
        },
        title = { Text(if (updateMode) "Update task" else "Create task") },
        text = {
            Column {
                TextField(
                    label = {
                        Text("Task title")
                    },
                    value = title,
                    placeholder = { Text("Enter title of task") },
                    onValueChange = {
                        title = it
                    }
                )
                TextField(
                    label = {
                        Text("Task description")
                    },
                    value = description,
                    placeholder = { Text("Enter description of task") },
                    onValueChange = {
                        description = it
                    }
                )
                OutlinedButton(
                    onClick = { expandedDropdown.value = true }) {
                    // TODO: a clearer message for both create/update task
                    Text("Select a deadline for the task (end of day)")
                }
                Text(selectedDate.value.toString())
                DateDropdown(monthOfDates, expandedDropdown, selectedDate)

                // We assume that when the user creates a task, it's not necessary to toggle task completion
                // e.g. assumption that new tasks are not finished
                if (updateMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Task completed?")
                        Checkbox(checked = isFinished == true, onCheckedChange = {
                            isFinished = it
                        })
                    }
                }
            }
        },
        confirmButton = {
            Button(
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
                Text(if (updateMode) "Update" else "Create")
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    openCreateUpdateDialog.value = false
                    selectedTask.value = null
                }) {
                Text("Cancel")
            }
            if (updateMode) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        onDeleteTask(selectedTask.value!!.id)
                        openCreateUpdateDialog.value = false
                        selectedTask.value = null
                    }) {
                    Text("Delete", color=MaterialTheme.colorScheme.onError)
                }
            }
        }
    )
}

class CalendarPage : Page() {
    override val pageName = "Weekly Calendar"

    private val today: LocalDate = LocalDate.now()

    @Composable
    override fun display(userState: UserState) {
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
                today,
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
                modifier = Modifier.fillMaxHeight().weight(1f) then Modifier.verticalScroll(rememberScrollState()),
            ) {
                for (day in daysOfWeek) {
                    CalendarItem(today, day, tasksList, openCreateUpdateDialog, selectedTask)
                }
            }
            Button(onClick = { openCreateUpdateDialog.value = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                Text("Create task")
            }
        }
    }
}