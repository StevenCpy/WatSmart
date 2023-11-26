package Notetaking

import Note
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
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
import UserState

@Composable
fun noteTaking(userState: UserState) {
    val openDialog = remember { mutableStateOf(false) }
    var notesList = mutableListOf<Note>()
    val openGetListNotesErrorDialog = rememberSaveable { mutableStateOf(false) }

    val errorMessage = "Could not get saved notes from server."
    if (openGetListNotesErrorDialog.value) {
        errorDialog(openGetListNotesErrorDialog, errorMessage)
    }

    runBlocking {
        launch {
            try {
                notesList = client.get("http://localhost:8080/notes") {
                    url {
                        parameters.append("username", userState.currentUser)
                    }
                    contentType(ContentType.Application.Json)
                }.body()
            } catch (ex: Exception) {
                openGetListNotesErrorDialog.value = true
                notesList = mutableListOf()
            }
        }
    }

    if (openDialog.value) {
        dialogAddNewNote(userState, openDialog, notesList)
    }

    Column(modifier = Modifier.fillMaxSize() then Modifier.verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.height(50.dp).fillMaxWidth().background(color = Color.LightGray)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxHeight().width(200.dp)) {
                Text("Notes", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.fillMaxSize().padding(horizontal=10.dp)) {
                Button(onClick = { openDialog.value = true }) {
                    Text("+ Add New Note")
                }
            }
        }
        Row(modifier = Modifier.fillMaxSize()) {
            displayNotes(userState, notesList)
        }
    }
}