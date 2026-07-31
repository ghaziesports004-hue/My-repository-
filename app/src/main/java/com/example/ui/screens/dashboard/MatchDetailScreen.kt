package com.example.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.viewmodel.AdminMatchViewModel
import com.example.viewmodel.MatchDetailViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    navController: NavController,
    matchId: String,
    matchViewModel: AdminMatchViewModel = viewModel(),
    detailViewModel: MatchDetailViewModel = viewModel()
) {
    val matches by matchViewModel.matches.collectAsState()
    val match = matches.find { it.id == matchId }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    val message by detailViewModel.message.collectAsState()
    val hasJoined by detailViewModel.hasJoined.collectAsState()
    val isLoading by detailViewModel.isLoading.collectAsState()
    
    var showJoinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(matchId) {
        detailViewModel.checkIfJoined(matchId)
    }

    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            detailViewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Match Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (match != null) {
                BottomAppBar {
                    Button(
                        onClick = { if (!hasJoined) showJoinDialog = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        enabled = !hasJoined && !isLoading
                    ) {
                        Text(if (hasJoined) "Already Joined" else "Join Match (${match.entryFee} Coins)")
                    }
                }
            }
        }
    ) { padding ->
        if (match == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Text("Match not found")
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState)) {
                AsyncImage(
                    model = match.imageUrl.ifBlank { "https://picsum.photos/600/300?random=${match.id}" },
                    contentDescription = "Match Image",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
                
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(match.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Map: ${match.mapName}", style = MaterialTheme.typography.bodyLarge)
                    Text("Mode: ${match.mode}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text("Rewards", style = MaterialTheme.typography.titleLarge)
                    Text("Per Kill: ${match.killReward} Coins", style = MaterialTheme.typography.bodyLarge)
                    Text("Survival: Varies by rank", style = MaterialTheme.typography.bodyLarge)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Rules", style = MaterialTheme.typography.titleLarge)
                    Text(match.matchRules.ifBlank { "Play fair and have fun." }, style = MaterialTheme.typography.bodyMedium)
                    
                    if (hasJoined) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Room Details", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                if (match.roomId.isNotBlank()) {
                                    Text("Room ID: ${match.roomId}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    Text("Password: ${match.roomPassword}", style = MaterialTheme.typography.bodyLarge)
                                } else {
                                    Text("Room details will be available before the match starts.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
            
            if (showJoinDialog) {
                var gameId by remember { mutableStateOf("") }
                var uid by remember { mutableStateOf("") }
                var teamName by remember { mutableStateOf("") }
                
                AlertDialog(
                    onDismissRequest = { showJoinDialog = false },
                    title = { Text("Join Match") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = gameId,
                                onValueChange = { gameId = it },
                                label = { Text(if (match.mode == "Solo") "Game ID" else "IGL Game ID") }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = uid,
                                onValueChange = { uid = it },
                                label = { Text(if (match.mode == "Solo") "UID" else "IGL UID") }
                            )
                            if (match.mode != "Solo") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = teamName,
                                    onValueChange = { teamName = it },
                                    label = { Text("Team Name") }
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            if (gameId.isNotBlank() && uid.isNotBlank() && (match.mode == "Solo" || teamName.isNotBlank())) {
                                detailViewModel.joinMatch(match, gameId, uid, teamName)
                                showJoinDialog = false
                            }
                        }) {
                            Text("Confirm Join")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showJoinDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
