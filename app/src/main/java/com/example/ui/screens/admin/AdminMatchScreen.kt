package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.model.Match
import com.example.viewmodel.AdminMatchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMatchScreen(navController: NavController, viewModel: AdminMatchViewModel = viewModel()) {
    val matches by viewModel.matches.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Matches") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Match")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    items(matches) { match ->
                        MatchItem(
                            match = match,
                            onDelete = { viewModel.deleteMatch(match.id) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        if (showAddDialog) {
            AddMatchDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { title, catId, imgUrl, map, time, mode, min, max, fee, killRew, rules ->
                    viewModel.addMatch(title, catId, imgUrl, map, time, mode, min, max, fee, killRew, rules)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun MatchItem(match: Match, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = match.title, style = MaterialTheme.typography.titleMedium)
                Text(text = "${match.mode} | Fee: ${match.entryFee}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AddMatchDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Long, String, Int, Int, Int, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var mapName by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Solo") }
    var entryFee by remember { mutableStateOf("10") }
    
    // Simplification for the sake of the prototype
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Match") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Match Title") }
                )
                OutlinedTextField(
                    value = mapName,
                    onValueChange = { mapName = it },
                    label = { Text("Map Name") }
                )
                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it },
                    label = { Text("Entry Fee") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onAdd(title, categoryId, "", mapName, System.currentTimeMillis() + 86400000, mode, 10, 100, entryFee.toIntOrNull() ?: 10, 5, "Rules")
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
