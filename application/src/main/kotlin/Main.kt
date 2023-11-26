import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowState
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import pages.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun displayTop(userState: UserState, darkMode: MutableState<Boolean>, onLogout: () -> Unit) {
    // Display current time
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    var currentTime by remember { mutableStateOf(LocalDateTime.now().format(formatter)) }
    LaunchedEffect(Unit) {
        while(true) {
            currentTime = LocalDateTime.now().format(formatter)
            delay(1000)
        }
    }

    Row(modifier = Modifier.height(80.dp).background(color = Color(0xff333333))) {
        Image(
            painter = painterResource("note-taking icon.png"),
            contentDescription = "logo",
            modifier = Modifier.fillMaxHeight()
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            "Welcome ${userState.currentUser}!",
            fontSize = 40.sp,
            color = Color.White,
            modifier = Modifier.align(alignment = Alignment.CenterVertically)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Row {
                Button(onClick = onLogout) {
                    Text("Logout")
                }
                Column(modifier = Modifier.padding(horizontal = 15.dp)) {
                    Text("Dark mode:", color = Color.White)
                    Switch(
                        checked = darkMode.value,
                        onCheckedChange = { darkMode.value = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Gray)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp).fillMaxHeight()
                    .align(alignment = Alignment.CenterVertically)
            ) {
                Text("Logged in as:", fontWeight = FontWeight.Bold, color = Color.White)
                Text(userState.currentUser, color = Color.White)
                Text(currentTime, fontSize = 11.sp, color = Color.White)
            }
        }
    }
}

@Composable
@Preview
fun App() {
    val pages = listOf(MainPage(), NewsPage(), CalendarPage(), NotesPage())
    var pageNum by remember { mutableStateOf(0) }

    // Login + Registration
    var userState by remember { mutableStateOf(UserState()) }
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
                    userState = userState.copy(currentUser = username, isLoggedIn = true)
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

    fun onLogout() {
        userState = userState.copy(currentUser = "", isLoggedIn = false)
    }

    if (!userState.isLoggedIn) {
        loginRegistration(::onLogin, ::onRegister, userSuccess, userError)
        return
    }

    MaterialTheme {
        Box(modifier = Modifier.fillMaxHeight().background(color = Color(userState.backgroundColor2))) {
            Column(modifier = Modifier.padding(20.dp)) {
                val darkMode = remember { mutableStateOf(true) }
                displayTop(userState, darkMode) { onLogout() }

                userState = if (darkMode.value) {
                    userState.copy(
                        backgroundColor1 = Colors.GRAY.hex,
                        backgroundColor2 = Colors.BLACK.hex,
                        textColor = Colors.WHITE.hex,
                        textColorBold = Colors.CYAN.hex
                    )
                } else {
                    userState.copy(
                        backgroundColor1 = Colors.WHITE.hex,
                        backgroundColor2 = Colors.WHITE.hex,
                        textColor = Colors.BLACK.hex,
                        textColorBold = Colors.RED.hex
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(pages[pageNum].pageName + " | ", color = Color(userState.textColor))
                    ClickableText(
                        AnnotatedString("Main page"),
                        onClick = { pageNum = 0 },
                        style = TextStyle(color = Color(userState.textColor))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("News"),
                        onClick = { pageNum = 1 },
                        style = TextStyle(color = Color(userState.textColor))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("Calendar"),
                        onClick = { pageNum = 2 },
                        style = TextStyle(color = Color(userState.textColor))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ClickableText(
                        AnnotatedString("Notes"),
                        onClick = { pageNum = 3 },
                        style = TextStyle(color = Color(userState.textColor))
                    )
                }
                Row {
                    pages[pageNum].display(userState)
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