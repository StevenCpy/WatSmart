package pages

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp


class CalendarPage : Page() {
    override val pageName = "Calendar"

    @Composable
    override fun display() {
        Column {
            Row {
                Text("This is $pageName page!", fontSize = 40.sp, color=Color.White)
            }
        }
    }
}