import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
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


// setup dark/light color theme
@Composable
fun AppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme =
        if (!darkTheme) {
            lightColorScheme(primary = Color.Black)
        } else {
            darkColorScheme(primary = Color.White)
        }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun displayTop(userState: UserState, darkMode: MutableState<Boolean>, onLogout: () -> Unit) {
    // Display current time
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    var currentTime by remember { mutableStateOf(LocalDateTime.now().format(formatter)) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalDateTime.now().format(formatter)
            delay(1000)
        }
    }

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.fillMaxWidth(),
        title = { Text("Welcome ${userState.currentUser}!") },
        actions = {
            IconButton(onClick = onLogout) {
                Icon(
                    painter = painterResource("logout.png"),
                    contentDescription = "logout",
                    modifier = Modifier.size(25.dp)
                )
            }
            IconButton(onClick = { darkMode.value = !darkMode.value }) {
                Icon(
                    painter = painterResource("darkMode.png"),
                    contentDescription = "dark mode",
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    )
}

@Composable
@Preview
fun App() {
    val pages = listOf(MainPage(), NewsPage(), CalendarPage(), EventsPage(), NotesPage())
    var pageNum by remember { mutableStateOf(0) }
    val pageIcons = listOf(
        painterResource("home.png"),
        painterResource("news.png"),
        painterResource("calendar.png"),
        painterResource("events.png"),
        painterResource("note.png"),
    )

    // Login + Registration
    var userState by remember { mutableStateOf(UserState()) }
    var userSuccess: String? by remember { mutableStateOf(null) }
    var userError: String? by remember { mutableStateOf(null) }

    val darkMode = remember { mutableStateOf(false) }

    fun onLogin(username: String, password: String) {
        runBlocking {
            launch {
                try {
                    val response: UserLoginRegistrationResponse = client.post("http://localhost:8080/login") {
                        contentType(ContentType.Application.Json)
                        setBody(UserLogin(username, password))
                    }.body()
                    if (response.success) {
                        userState = userState.copy(currentUser = username, isLoggedIn = true)
                    } else {
                        userError = response.error
                    }
                } catch (e: Exception) {
                    userError = e.message
                }
            }
        }
    }

    fun onRegister(username: String, name: String, password: String) {
        runBlocking {
            launch {
                try {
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
                } catch (e: Exception) {
                    userError = e.message
                }
            }
        }
    }

    fun onLogout() {
        userState = userState.copy(currentUser = "", isLoggedIn = false)
        userSuccess = null
        userError = null
    }

    if (!userState.isLoggedIn) {
        loginRegistration(::onLogin, ::onRegister, userSuccess, userError)
        return
    }

    userError = null;

    AppTheme(darkMode.value) {
        Box(modifier = Modifier.fillMaxHeight().background(color = MaterialTheme.colorScheme.background)) {
            Column(modifier = Modifier.padding(20.dp)) {
                // title section
                displayTop(userState, darkMode) { onLogout() }

                // navigation bar
                NavigationBar (
                    modifier = Modifier.fillMaxWidth()
                ) {
                    pages.forEachIndexed { index, page ->
                        NavigationBarItem(
                            icon =  { Icon(pageIcons[index], contentDescription = null, modifier = Modifier.size(30.dp)) },
                            label = { Text(page.pageName) },
                            selected = pageNum == index,
                            onClick = { pageNum = index }
                        )
                    }
                }

                // display page content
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
        title = "WatSmart for UWaterloo Students",
        icon = painterResource("note-taking icon.png"),
        resizable = false
    ) {
        App()
    }
}