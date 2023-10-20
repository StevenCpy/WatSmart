import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp


@Composable
@Preview
fun loginRegistration(onlogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLogin) {
            Text(text = "Login")
        } else {
            Text(text = "Register")
        }
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") }
        )
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        if (!isLogin) {
            TextField(
                value = password2,
                onValueChange = { password2 = it },
                label = { Text("Confirm Password") },
                visualTransformation = PasswordVisualTransformation()
            )
        }
        Button(
            onClick = {
                onlogin()
            }
        ) {
            if (isLogin) {
                Text(text = "Login")
            } else {
                Text(text = "Register")
            }
        }
        Button(
            onClick = {
                isLogin = !isLogin
            }
        ) {
            if (isLogin) {
                Text(text = "Don't have an account? Register")
            } else {
                Text(text = "Already have an account? Login")
            }
        }
    }
}
