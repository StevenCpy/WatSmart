package pages

import Notetaking.noteTaking
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*

class NotesPage : Page() {
    override val pageName = "Notes"

    @Composable
    override fun display() {
        Column {
            Row {
                noteTaking()
            }
        }
    }
}