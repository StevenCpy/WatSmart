package Notetaking

import Note
import UserState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

@Composable
fun displayNotes(userState: UserState, notesList: MutableList<Note>) {
    val updateUI = rememberSaveable { mutableStateOf(false) }
    updateUI.value

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 128.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(notesList) { note ->
            val openSaveDialog = rememberSaveable { mutableStateOf(false) }
            if (openSaveDialog.value) {
                saveNoteDialog(userState, note, openSaveDialog, notesList, updateUI)
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(120.dp)
                    .clickable { openSaveDialog.value = true }
                    .padding(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Icon(
                        painter = painterResource("document.png"),
                        contentDescription = "Note Icon",
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.weight(1f, fill = false))
                    Text(
                        text = note.title,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(100.dp)
                            .padding(horizontal = 8.dp),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}