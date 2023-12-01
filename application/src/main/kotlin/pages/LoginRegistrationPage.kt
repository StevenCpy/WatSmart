import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import pages.m3

@Composable
fun StatusText(userSuccess: String?, userError: String?) {
    if (userError != null) {
        Text(text = userError, modifier = Modifier.padding(vertical = 20.dp), color = Color.Red)
    }
    if (userSuccess != null) {
        Text(text = userSuccess, modifier = Modifier.padding(vertical = 20.dp), color = Color(75, 181, 67))
    }
}

@Composable
@Preview
fun loginRegistration(
    onLogin: (username: String, password: String) -> Unit,
    onRegister: (username: String, name: String, password: String) -> Unit,
    userSuccess: String?,
    userError: String?
) {
    var username by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    fun validatePasswordMatch() {
        if (isLogin) {
            isError = false
            return
        }
        isError = password != passwordConfirmation
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLogin) {
            Text(
                text = "Login",
                modifier = Modifier.padding(vertical = 20.dp),
                style = MaterialTheme.typography.h5
            )
        } else {
            Text(text = "Register", modifier = Modifier.padding(vertical = 20.dp), style = MaterialTheme.typography.h5)
        }
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") }
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (!isLogin) {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        TextField(
            value = password,
            onValueChange = {
                password = it
                validatePasswordMatch()
            },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (!isLogin) {
            TextField(
                value = passwordConfirmation,
                onValueChange = {
                    passwordConfirmation = it
                    validatePasswordMatch()
                },
                label = { Text("Confirm Password") },
                visualTransformation = PasswordVisualTransformation(),
                isError = isError,
                supportingText = {
                    if (isError) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = "Passwords do not match",
                            color = m3.colorScheme.error,
                        )
                    }
                }
            )
        }
        StatusText(userSuccess, userError)
        Button(
            enabled = (isLogin && username.trim()
                .isNotEmpty() && password.isNotEmpty()) || (!isLogin && username.trim()
                .isNotEmpty() && password.isNotEmpty() && passwordConfirmation.isNotEmpty() &&
                    password == passwordConfirmation && name.trim().isNotEmpty()),
            onClick = {
                if (isLogin) {
                    onLogin(username, password)
                } else {
                    onRegister(username, name, password)
                }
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
