package pages

import Notetaking.noteTaking
import UserState
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*

class NotesPage : Page() {
    override val pageName = "Notes"

    @Composable
    override fun display(userState: UserState) {
        Column {
            Row {
                noteTaking(userState)
            }
        }
    }
}