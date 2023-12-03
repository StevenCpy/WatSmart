package Notetaking

import Note
import UserState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.text.font.FontWeight

@Composable
fun displayNotes(userState: UserState, notesList: SnapshotStateList<Note>) {
    Column(modifier = Modifier.fillMaxSize() then Modifier.verticalScroll(rememberScrollState())) {
        notesList.forEach {
            val openSaveDialog = rememberSaveable { mutableStateOf(false) }
            if (openSaveDialog.value) {
                saveNoteDialog(userState, it, openSaveDialog, notesList)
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
                    Row {
                        Icon(
                            painter = painterResource("document.png"),
                            contentDescription = "Note Icon",
                            modifier = Modifier
                                .size(30.dp)
                        )
                        Text(
                            text = it.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 10.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = it.content,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}