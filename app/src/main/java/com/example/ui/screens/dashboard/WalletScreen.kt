package com.example.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import com.example.util.findActivity
import com.example.util.UnityAdsManager
import android.app.Activity
import com.example.viewmodel.WalletViewModel
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.AuthState

@Composable
fun WalletScreen(authViewModel: AuthViewModel, viewModel: WalletViewModel = viewModel()) {
    val authState by authViewModel.authState.collectAsState()
    val user = (authState as? AuthState.Authenticated)?.user

    val context = LocalContext.current
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showConvertDialog by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            com.example.ui.components.UnityBannerAd()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Wallet", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Available Coins: ${user?.availableCoins ?: 0}", style = MaterialTheme.typography.titleMedium)
                    Text("Winning Coins: ${user?.winningCoins ?: 0}", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Button(onClick = { showDepositDialog = true }) { Text("Deposit") }
                        Button(onClick = { showWithdrawDialog = true }) { Text("Withdraw") }
                        Button(onClick = { showConvertDialog = true }) { Text("Convert") }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Earn Coins", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Watch short videos to earn free coins!")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val activity = context.findActivity()
                            if (activity != null) {
                                UnityAdsManager.loadAndShowRewardedAd(activity) {
                                    viewModel.addAdRewardCoins(10)
                                }
                            } else {
                                Toast.makeText(context, "Activity reference unavailable", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Watch Ad")
                    }
                }
            }
        }
        
        if (showDepositDialog) {
            DepositDialog(
                onDismiss = { showDepositDialog = false },
                onSubmit = { amount, type, holder, tid ->
                    viewModel.requestDeposit(amount, type, holder, tid)
                    showDepositDialog = false
                }
            )
        }
        
        if (showWithdrawDialog) {
            WithdrawDialog(
                onDismiss = { showWithdrawDialog = false },
                onSubmit = { amount, type, holder, number ->
                    viewModel.requestWithdraw(amount, type, holder, number)
                    showWithdrawDialog = false
                }
            )
        }
        
        if (showConvertDialog) {
            ConvertDialog(
                onDismiss = { showConvertDialog = false },
                onSubmit = { amount ->
                    viewModel.convertCoins(amount)
                    showConvertDialog = false
                }
            )
        }
    }
}

@Composable
fun DepositDialog(onDismiss: () -> Unit, onSubmit: (Int, String, String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var tid by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deposit Coins") },
        text = {
            Column {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (Coins)") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Account Type (e.g. Easypaisa)") })
                OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Account Holder") })
                OutlinedTextField(value = tid, onValueChange = { tid = it }, label = { Text("Transaction ID") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toIntOrNull() ?: 0
                if (amt > 0 && type.isNotBlank() && holder.isNotBlank() && tid.isNotBlank()) {
                    onSubmit(amt, type, holder, tid)
                }
            }) { Text("Submit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WithdrawDialog(onDismiss: () -> Unit, onSubmit: (Int, String, String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Withdraw Coins") },
        text = {
            Column {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (Coins)") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Account Type (e.g. JazzCash)") })
                OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Account Holder") })
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Account Number") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toIntOrNull() ?: 0
                if (amt > 0 && type.isNotBlank() && holder.isNotBlank() && number.isNotBlank()) {
                    onSubmit(amt, type, holder, number)
                }
            }) { Text("Submit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConvertDialog(onDismiss: () -> Unit, onSubmit: (Int) -> Unit) {
    var amount by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Convert Winning Coins") },
        text = {
            Column {
                Text("Convert your winning coins into deposit coins to enter more matches.")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount to Convert") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toIntOrNull() ?: 0
                if (amt > 0) {
                    onSubmit(amt)
                }
            }) { Text("Convert") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
