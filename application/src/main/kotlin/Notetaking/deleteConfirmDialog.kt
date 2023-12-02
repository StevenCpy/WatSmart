package Notetaking

import Note
import NoteResponse
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import pages.m3

// dialog opens if openDeleteConfirmDialog is true
@Composable
fun deleteConfirmDialog(note: Note, openDeleteConfirmDialog: MutableState<Boolean>,
                        openSaveDialog: MutableState<Boolean>, notesList: MutableList<Note>, updateUI: MutableState<Boolean>) {
    var text by remember { mutableStateOf ("") }
    var confirmEnabled by remember { mutableStateOf (false) }
    val openDeleteNoteErrorDialog = rememberSaveable { mutableStateOf(false) }

    if (text == "DELETE") {
        confirmEnabled = true
    }

    val errorMessage = "Note could not be deleted.  Try again."
    if (openDeleteNoteErrorDialog.value) {
        errorDialog(openDeleteNoteErrorDialog, errorMessage)
    }

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Permanently delete '${note.title}'?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = m3.colorScheme.onBackground) },
        text = {
            TextField(
                value = text,
                placeholder = { Text("Type DELETE and press Confirm", color = m3.colorScheme.onBackground) },
                onValueChange = {
                    text = it
                },
                colors = TextFieldDefaults.textFieldColors(textColor = m3.colorScheme.onBackground)
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    // send request to delete note from database
                    runBlocking {
                        launch {
                            try {
                                val response: NoteResponse = client.delete("http://localhost:8080/notes/${note.id}") {
                                    contentType(ContentType.Application.Json)
                                }.body()
                                // delete Note from notesList
                                notesList.removeAll { it.id == note.id }

                                openDeleteConfirmDialog.value = false
                                openSaveDialog.value = false
                                confirmEnabled = false
                                updateUI.value = !updateUI.value    // recompose Notes page after delete note
                            } catch (ex : Exception) {
                                openDeleteNoteErrorDialog.value = true
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer,
                    disabledBackgroundColor = Color.Gray
                ),
                enabled = confirmEnabled
            ) {
                Text("Confirm", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        dismissButton = {
            Button(
                onClick = { openDeleteConfirmDialog.value = false },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = m3.colorScheme.primaryContainer
                ),
            ) {
                Text("Cancel", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        backgroundColor = m3.colorScheme.background,
    )
}