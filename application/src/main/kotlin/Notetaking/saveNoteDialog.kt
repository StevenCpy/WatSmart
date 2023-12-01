package Notetaking

import Note
import NoteClient
import NoteResponse
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import UserState
import androidx.compose.foundation.text.BasicTextField

@Composable
fun saveNoteDialog(userState: UserState, note: Note, openSaveDialog: MutableState<Boolean>, notesList: MutableList<Note>, updateUI: MutableState<Boolean>) {
    var title by rememberSaveable{ mutableStateOf(note.title) }
    var text by rememberSaveable{ mutableStateOf(note.content) }
    var saveEnabled by rememberSaveable{ mutableStateOf(false) }
    val openSaveNoteErrorDialog = rememberSaveable { mutableStateOf(false) }

    val errorMessage = "Note could not be updated.  Try again."
    if (openSaveNoteErrorDialog.value) {
        errorDialog(openSaveNoteErrorDialog, errorMessage)
    }

    Dialog(
        onDismissRequest = {}
    ) {
        Column(modifier = Modifier.background(color = MaterialTheme.colorScheme.background).fillMaxWidth()) {
            Row(modifier = Modifier.align(Alignment.End)) {
                Button(
                    onClick = { openSaveDialog.value = false },
                    modifier = Modifier.padding(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colorScheme.background)
                ) {
                    Text("X", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Column(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                BasicTextField(
                    value = title,
                    onValueChange = {
                        title = if (it.length <= TITLE_MAX_LENGTH) it else title
                        saveEnabled = (title != note.title) or (text != note.content)  // Save button only active if title or content changes
                    },
                    textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
                )
            }
            Row(modifier = Modifier.height(400.dp)) {
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                        saveEnabled = (title != note.title) or (text != note.content)   // Save button only active if title or content changes
                    },
                    modifier = Modifier.fillMaxSize().padding(horizontal = 30.dp).verticalScroll(state = rememberScrollState()),
                    textStyle = TextStyle(fontSize = 20.sp, color = MaterialTheme.colorScheme.primary),
                )
            }
            Row(modifier = Modifier.fillMaxWidth().padding(5.dp), horizontalArrangement = Arrangement.End) {
                val openDeleteConfirmDialog = remember { mutableStateOf(false) }

                if (openDeleteConfirmDialog.value) {
                    deleteConfirmDialog(note, openDeleteConfirmDialog, openSaveDialog, notesList, updateUI)
                }

                Button(
                    onClick = { openDeleteConfirmDialog.value = true },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red)
                ) {
                    Text("Delete note", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(310.dp))

                Button(
                    onClick = {
                        note.title = title
                        note.content = text
                        runBlocking {
                            launch {
                                try {
                                    val response: NoteResponse = client.put("http://localhost:8080/notes/${note.id}") {
                                        contentType(ContentType.Application.Json)
                                        setBody(NoteClient(userState.currentUser, note.title, note.content))
                                    }.body()
                                    saveEnabled = false
                                    openSaveDialog.value = false
                                    updateUI.value = !updateUI.value    // recompose Notes page after updating note
                                } catch (ex : Exception) {
                                    openSaveNoteErrorDialog.value = true
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Green),
                    enabled = saveEnabled
                ) {
                    Text("Save note", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}