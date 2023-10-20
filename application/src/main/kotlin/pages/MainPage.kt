package pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainPage : Page() {
    override val pageName = "Main"

    @Composable
    override fun display() {
        Column {
            Row {
                Text("Welcome to $pageName page!", fontSize = 40.sp, color=Color.White)
            }
            Spacer(modifier = Modifier.size(10.dp))
            Row(modifier = Modifier.height(200.dp)) {
                Box(modifier = Modifier.fillMaxWidth(0.5F).fillMaxHeight().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
                    Text("Weather", modifier = Modifier.fillMaxWidth().padding(5.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.fillMaxWidth().fillMaxHeight().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
                    Text("Calendar", modifier = Modifier.fillMaxWidth().padding(5.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.size(10.dp))
            Row(modifier = Modifier.height(200.dp)) {
                Box(modifier = Modifier.fillMaxWidth().fillMaxHeight().border(BorderStroke(5.dp, Color(0xff333333))).background(color = Color.Gray)) {
                    Text("News", modifier = Modifier.fillMaxWidth().padding(5.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}