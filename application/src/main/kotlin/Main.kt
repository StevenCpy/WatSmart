import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowState
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import pages.CalendarPage
import pages.MainPage
import pages.NotesPage
import pages.newsPage
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun displayTop(currentTime: String, currentUser: String) {
    Row(modifier = Modifier.height(80.dp).background(color = Color(0xff333333))) {
        Image(
            painter = painterResource("note-taking icon.png"),
            contentDescription = "logo",
            modifier = Modifier.fillMaxHeight()
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            "Welcome!",
            fontSize = 40.sp,
            color = Color.White,
            modifier = Modifier.align(alignment = Alignment.CenterVertically)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            val imageModifier = Modifier.size(60.dp).clip(CircleShape)

            Image(
                painter = painterResource("FB_pfp_icon.jpg"),
                contentDescription = "pfp",
                modifier = imageModifier.align(alignment = Alignment.CenterVertically)
            )

            Column(
                modifier = Modifier.padding(horizontal = 10.dp).fillMaxHeight()
                    .align(alignment = Alignment.CenterVertically)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Logged in as:", fontWeight = FontWeight.Bold, color = Color.White)
                Text(currentUser, color = Color.White)
                Text(currentTime, fontSize = 11.sp, color = Color.White)
            }
        }
    }
}

@Composable
@Preview
fun App() {
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json()
        }
    }

    val pages = listOf(MainPage(), newsPage(), CalendarPage(), NotesPage())
    var pageNum by remember { mutableStateOf(0) }

    // Login + Registration
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf("") }
    var userSuccess: String? by remember { mutableStateOf(null) }
    var userError: String? by remember { mutableStateOf(null) }

    fun onLogin(username: String, password: String) {
        runBlocking {
            launch {
                val response: UserLoginRegistrationResponse = client.post("http://localhost:8080/login") {
                    contentType(ContentType.Application.Json)
                    setBody(UserLogin(username, password))
                }.body()
                if (response.success) {
                    currentUser = username
                    isLoggedIn = true
                } else {
                    userError = response.error
                }
            }
        }
    }

    fun onRegister(username: String, name: String, password: String) {
        runBlocking {
            launch {
                val response: UserLoginRegistrationResponse = client.post("http://localhost:8080/register") {
                    contentType(ContentType.Application.Json)
                    setBody(UserRegistration(username, name, password))
                }.body()
                if (response.success) {
                    userSuccess = "Successful registration. Please log in."
                    userError = null
                } else {
                    userError = response.error
                }
            }
        }
    }

    if (!isLoggedIn) {
        loginRegistration(::onLogin, ::onRegister, userSuccess, userError)
        return
    }

    MaterialTheme {
        Box(modifier = Modifier.fillMaxHeight().background(color = Color(0xff121212))) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Display current time
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val currentTime = LocalDateTime.now().format(formatter)
                displayTop(currentTime, currentUser)

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(pages[pageNum].pageName + " | ", color = Color.White)
                    ClickableText(
                        AnnotatedString("Main page"),
                        onClick = { pageNum = 0 },
                        style = TextStyle(color = Color.White)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("News"),
                        onClick = { pageNum = 1 },
                        style = TextStyle(color = Color.White)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("Calendar"),
                        onClick = { pageNum = 2 },
                        style = TextStyle(color = Color.White)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("Notes"),
                        onClick = { pageNum = 3 },
                        style = TextStyle(color = Color.White)
                    )
                }
                Row {
                    pages[pageNum].display()
                }
            }
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        state = WindowState(height = 750.dp),
        title = "Note-taking App",
        icon = painterResource("note-taking icon.png")
    ) {
        App()
    }
}