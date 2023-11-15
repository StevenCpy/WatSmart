package Notetaking

import Note
import NoteResponse
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@Composable
fun deleteConfirmDialog(note : Note, openDeleteConfirmDialog : MutableState<Boolean>,
                        openSaveDialog : MutableState<Boolean>, notesList : MutableList<Note>) {
    var text by remember { mutableStateOf ("Type DELETE and press Confirm") }
    var confirmEnabled by remember { mutableStateOf (false) }
    val openDeleteNoteErrorDialog = rememberSaveable { mutableStateOf(false) }

    if (text == "DELETE") {
        confirmEnabled = true
    }

    val errorMessage = "Note could not be deleted.  Try again."
    if (openDeleteNoteErrorDialog.value) {
        errorDialog(openDeleteNoteErrorDialog, errorMessage)
    }

    Dialog(
        onDismissRequest = {
            // openDeleteConfirmDialog.value = false
        }
    ) {
        Column(modifier = Modifier.padding(5.dp).background(color = Color.White)) {
            Row {
                Text("Are you sure you want to delete the note titled '${note.title}'?", fontWeight = FontWeight.Bold)
            }
            Row {
                Text("Type DELETE then press Confirm", fontWeight = FontWeight.Bold)
            }
            Row {
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                    }
                )
            }
            Row(modifier = Modifier.fillMaxWidth().padding(5.dp), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = {
                        openDeleteConfirmDialog.value = false
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Gray)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(50.dp))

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
                                } catch (ex : Exception) {
                                    openDeleteNoteErrorDialog.value = true
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red),
                    enabled = confirmEnabled
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}