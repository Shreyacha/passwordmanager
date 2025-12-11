package com.example.passwordmanager.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.passwordmanager.ui.components.PasswordStrengthMeter
import com.example.passwordmanager.utils.PasswordGenerator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSheet(
    initialAccount: String = "",
    initialUser: String = "",
    initialPassword: String = "",
    title: String = "Add New Account",
    onSave: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var account by remember { mutableStateOf(initialAccount) }
    var username by remember { mutableStateOf(initialUser) }
    var password by remember { mutableStateOf(initialPassword) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = account, onValueChange = { account = it }, label = { Text("Account Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username / Email") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), trailingIcon = {
            TextButton(onClick = { password = PasswordGenerator.generate(14) }) { Text("Generate") }
        })
        Spacer(Modifier.height(8.dp))
        PasswordStrengthMeter(password)
        Spacer(Modifier.height(12.dp))
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { onCancel() }) { Text("Cancel") }
            Button(onClick = {
                if (account.isBlank()) { error = "Account is required"; return@Button }
                if (username.isBlank()) { error = "Username required"; return@Button }
                if (password.isBlank()) { error = "Password required"; return@Button }
                error = null
                onSave(account.trim(), username.trim(), password)
            }) {
                Text(if (title == "Edit Password") "Save Changes" else "Add New Account")

            }
        }
    }
}

@Composable
fun DetailsSheet(
    account: String,
    username: String,
    encryptedPassword: String,
    onShowPassword: suspend (String) -> String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var show by remember { mutableStateOf(false) }
    var plain by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            // handle drag indicator
            Spacer(modifier = Modifier.height(6.dp))
        }
        Text("Account Details", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("Account Type")
        Text(account, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Username / Email")
        Text(username, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text("Password")
        if (show && plain != null) {
            Text(plain!!, style = MaterialTheme.typography.bodyLarge)
        } else {
            Text("********", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { onEdit() }) { Text("Edit") }
            Button(colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), onClick = { onDelete() }) {
                Text("Delete")
            }
            OutlinedButton(onClick = {
                if (!show) {
                    // decrypt
                    scope.launch {
                        plain = onShowPassword(encryptedPassword)
                        show = true
                    }
                } else {
                    show = false
                }
            }) {
                Text(if (show) "Hide" else "Show")
            }
        }
    }
}
