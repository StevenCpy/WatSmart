package Notetaking

import Note
import NoteClient
import NoteResponse
import UserState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import pages.m3

// createNewNote creates a new Note object and returns it.  It also saves it to MongoDB
fun createNewNote(userState: UserState, title: String) : Pair<String, Note> {
    val newNote = Note(id="", userState.currentUser, title, content="")
    var status = ""
    // save note to csv
    runBlocking {
        launch {
            try {
                val response: NoteResponse = client.post("http://localhost:8080/notes") {
                    contentType(ContentType.Application.Json)
                    setBody(NoteClient(userState.currentUser, newNote.title, newNote.content))
                }.body()
                newNote.id = response.noteId.toString()
                status = "SUCCESS"

            } catch (ex : Exception) {
                status = "FAIL"
            }
        }
    }
    return Pair(status, newNote)
}

// dialog opens if openDialog is true
// creates a new Note object using createNewNote, then adds it to the list of notes
@Composable
fun dialogAddNewNote(userState: UserState, openDialog: MutableState<Boolean>, notesList: MutableList<Note>) {
    var title by rememberSaveable { mutableStateOf("") }
    val openAddNewNoteErrorDialog = rememberSaveable { mutableStateOf(false) }

    val errorMessage = "Note could not be added.  Try again."
    if (openAddNewNoteErrorDialog.value) {
        errorDialog(openAddNewNoteErrorDialog, errorMessage)
    }

    AlertDialog(
        onDismissRequest = {},
        title = {Text("Create note", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = m3.colorScheme.onBackground)},
        text = {
            TextField(
                value = title,
                placeholder = { Text("Enter title of new note", color = m3.colorScheme.onBackground) },
                label = { Text("Title", color = m3.colorScheme.onBackground) },
                onValueChange = {
                    title = if (it.length <= TITLE_MAX_LENGTH) it else title
                },
                colors = TextFieldDefaults.textFieldColors(textColor = m3.colorScheme.onBackground)
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer,
                    disabledBackgroundColor = Color.Gray
                ),
                enabled = title.trim().isNotEmpty(),
                onClick = {
                    val (status, newNote) = createNewNote(userState, title)
                    if (status == "SUCCESS") {
                        notesList.add(newNote)
                    } else {
                        openAddNewNoteErrorDialog.value = true
                    }
                    openDialog.value = false
                }) {
                Text("Create note", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        dismissButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer
                ),
                onClick = { openDialog.value = false }) {
                Text("Cancel", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        backgroundColor = m3.colorScheme.background,
    )
}