package com.example.passwordmanager.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.passwordmanager.viewmodel.PasswordViewModel
import com.example.passwordmanager.viewmodel.UiPasswordItem
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: PasswordViewModel,
    onAddClicked: () -> Unit,
    onShowDetails: (UiPasswordItem) -> Unit
) {
    val items by vm.allPasswords.collectAsState()
    val scope = rememberCoroutineScope()

    Scaffold(
        floatingActionButton = {

            FloatingActionButton(
                onClick = onAddClicked,
                modifier = Modifier
                    .padding(20.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
        topBar = {
            TopAppBar(title = {  Text(
                "Password Manager",
                style = MaterialTheme.typography.titleLarge
            ) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(12.dp)
        ) {
            items(items) { item ->
                PasswordCard(item, onClick = { onShowDetails(item) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PasswordCard(item: UiPasswordItem, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(30.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(30.dp),
        color = Color.White
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.accountType, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text("*******", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onClick) {
                Text(">")
            }
        }
    }
}
