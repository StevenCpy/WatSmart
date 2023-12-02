package Notetaking

import Note
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import UserState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import pages.m3

const val TITLE_MAX_LENGTH = 30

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

    Row(verticalAlignment = Alignment.Top) {
        Column(
            modifier = Modifier.fillMaxHeight().weight(1f).padding(end = 20.dp, top = 10.dp),
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                displayNotes(userState, notesList)
            }
        }
        OutlinedButton(
            modifier = Modifier.size(65.dp).align(Alignment.Bottom),
            onClick = { openDialog.value = true },
            shape = CircleShape,
            colors = androidx.compose.material.ButtonDefaults.outlinedButtonColors(
                backgroundColor = m3.colorScheme.primaryContainer,
                contentColor = m3.colorScheme.onPrimaryContainer
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(25.dp))
        }
    }
}