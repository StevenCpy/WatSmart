package Notetaking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import pages.m3

@Composable
fun errorDialog(openErrorDialog: MutableState<Boolean>, errorMessage: String) {
    AlertDialog(
        onDismissRequest = {
            openErrorDialog.value = false
        },
        title = { Text("Status", color = m3.colorScheme.onBackground) },
        text = {
            Column {
                Text(errorMessage, color = m3.colorScheme.onBackground)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    openErrorDialog.value = false
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = m3.colorScheme.primaryContainer),
            ) {
                Text("OK", color = m3.colorScheme.onPrimaryContainer)
            }
        },
        backgroundColor = m3.colorScheme.background
    )
}