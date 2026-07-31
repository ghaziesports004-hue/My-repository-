package com.example.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.AuthState

import com.example.ui.components.UnityBannerAd

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.AdminMatchViewModel
import com.example.viewmodel.AdminSliderViewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.clickable

@Composable
fun HomeScreen(navController: androidx.navigation.NavController, authViewModel: AuthViewModel, matchViewModel: AdminMatchViewModel = viewModel(), sliderViewModel: AdminSliderViewModel = viewModel()) {
    val authState by authViewModel.authState.collectAsState()
    val user = (authState as? AuthState.Authenticated)?.user
    val matches by matchViewModel.matches.collectAsState()
    val sliders by sliderViewModel.sliders.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        UnityBannerAd()
        
        LazyColumn(modifier = Modifier.weight(1f)) {
        item {
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Welcome, ${user?.username ?: "Player"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Available Coins: ${user?.availableCoins ?: 0}", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            if (sliders.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sliders) { slider ->
                        Card(
                            modifier = Modifier.width(300.dp).height(150.dp)
                            // Could add click to open webLink here
                        ) {
                            AsyncImage(
                                model = slider.imageUrl,
                                contentDescription = "Slider Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Upcoming Matches",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(matches.size) { index ->
            val match = matches[index]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { navController.navigate(com.example.ui.navigation.Screen.MatchDetail.createRoute(match.id)) },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    AsyncImage(
                        model = match.imageUrl.ifBlank { "https://picsum.photos/400/200?random=${match.id}" },
                        contentDescription = "Match Image",
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(match.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mode: ${match.mode}")
                            Text("Map: ${match.mapName}")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Entry Fee: ${match.entryFee} Coins", color = MaterialTheme.colorScheme.primary)
                            Text("Per Kill: ${match.killReward} Coins")
                        }
                    }
                }
            }
        }
    }
    }
}
