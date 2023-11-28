package Notetaking

import Note
import UserState
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun displayNotes(userState: UserState, notesList: MutableList<Note>) {
    Column {
        notesList.forEach {
            Row(modifier = Modifier.height(60.dp)) {
                Box(modifier = Modifier.fillMaxHeight().padding(10.dp)) {
                    Text(it.title, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
                }
                val openSaveDialog = rememberSaveable{ mutableStateOf(false) }

                Button(onClick = {
                    openSaveDialog.value = true
                }) {
                    Text("Open Note")
                }

                if (openSaveDialog.value) {
                    saveNoteDialog(userState, it, openSaveDialog, notesList)
                }
            }
        }
    }
}