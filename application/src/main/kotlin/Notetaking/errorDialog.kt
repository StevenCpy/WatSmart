package Notetaking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun errorDialog(openErrorDialog : MutableState<Boolean>, errorMessage : String) {
    Dialog(
        onDismissRequest = {
            // openErrorDialog.value = false
        }
    ) {
        Column(modifier = Modifier.background(color = Color.Gray)) {
            Row {
                Text(errorMessage, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Row(modifier = Modifier.align(Alignment.End)) {
                Button(
                    onClick = { openErrorDialog.value = false }
                ) {
                    Text("OK", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}