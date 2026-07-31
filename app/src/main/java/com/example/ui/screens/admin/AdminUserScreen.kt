package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.model.User
import com.example.viewmodel.AdminUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserScreen(navController: NavController, viewModel: AdminUserViewModel = viewModel()) {
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showBanDialog by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<User?>(null) }
    var banReason by remember { mutableStateOf("") }
    var banDevice by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Users") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    items(users) { user ->
                        UserItem(
                            user = user,
                            onBan = {
                                selectedUser = user
                                showBanDialog = true
                            },
                            onUnban = { viewModel.unbanUser(user.uid, user.deviceId) },
                            onDelete = { viewModel.deleteUser(user.uid) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        if (showBanDialog && selectedUser != null) {
            AlertDialog(
                onDismissRequest = { showBanDialog = false },
                title = { Text("Ban ${selectedUser?.username}") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = banReason,
                            onValueChange = { banReason = it },
                            label = { Text("Ban Reason / Notice") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = banDevice, onCheckedChange = { banDevice = it })
                            Text("Ban Device (Prevent New Accounts)")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.banUser(selectedUser!!.uid, banReason, selectedUser!!.deviceId, banDevice)
                            showBanDialog = false
                            banReason = ""
                            banDevice = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Ban")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBanDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun UserItem(user: User, onBan: () -> Unit, onUnban: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.username, style = MaterialTheme.typography.titleMedium)
                Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
                if (user.isBanned) {
                    Text(text = "BANNED: ${user.banReason}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            Row {
                if (user.isBanned) {
                    IconButton(onClick = onUnban) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Unban", tint = Color.Green)
                    }
                } else {
                    IconButton(onClick = onBan) {
                        Icon(Icons.Default.Block, contentDescription = "Ban", tint = MaterialTheme.colorScheme.error)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                }
            }
        }
    }
}
