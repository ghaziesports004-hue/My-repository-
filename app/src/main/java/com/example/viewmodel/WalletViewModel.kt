package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Transaction
import com.example.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WalletViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    fun requestDeposit(amount: Int, accountType: String, accountHolder: String, transactionId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = auth.currentUser ?: return@launch
                val userSnapshot = db.collection("users").document(user.uid).get().await()
                val userData = userSnapshot.toObject(User::class.java) ?: return@launch

                val id = UUID.randomUUID().toString()
                val transaction = Transaction(
                    id = id,
                    uid = user.uid,
                    username = userData.username,
                    amount = amount,
                    type = "Deposit",
                    accountType = accountType,
                    accountHolder = accountHolder,
                    transactionId = transactionId
                )
                db.collection("transactions").document(id).set(transaction).await()
                _message.value = "Deposit request submitted successfully!"
            } catch (e: Exception) {
                _message.value = "Failed to submit request: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun requestWithdraw(amount: Int, accountType: String, accountHolder: String, accountNumber: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = auth.currentUser ?: return@launch
                val userSnapshot = db.collection("users").document(user.uid).get().await()
                val userData = userSnapshot.toObject(User::class.java) ?: return@launch

                if (userData.winningCoins < amount) {
                    _message.value = "Insufficient winning coins!"
                    return@launch
                }

                // Deduct coins pending approval
                db.collection("users").document(user.uid).update("winningCoins", userData.winningCoins - amount).await()

                val id = UUID.randomUUID().toString()
                val transaction = Transaction(
                    id = id,
                    uid = user.uid,
                    username = userData.username,
                    amount = amount,
                    type = "Withdraw",
                    accountType = accountType,
                    accountHolder = accountHolder,
                    accountNumber = accountNumber
                )
                db.collection("transactions").document(id).set(transaction).await()
                _message.value = "Withdraw request submitted successfully!"
            } catch (e: Exception) {
                _message.value = "Failed to submit request: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun convertCoins(amount: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = auth.currentUser ?: return@launch
                val userSnapshot = db.collection("users").document(user.uid).get().await()
                val userData = userSnapshot.toObject(User::class.java) ?: return@launch

                if (userData.winningCoins < amount) {
                    _message.value = "Insufficient winning coins to convert!"
                    return@launch
                }

                // Transfer winning coins to available coins
                db.collection("users").document(user.uid).update(
                    "winningCoins", userData.winningCoins - amount,
                    "availableCoins", userData.availableCoins + amount
                ).await()

                _message.value = "Successfully converted $amount winning coins to deposit coins!"
            } catch (e: Exception) {
                _message.value = "Failed to convert coins: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addAdRewardCoins(amount: Int = 10) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = auth.currentUser ?: return@launch
                val userSnapshot = db.collection("users").document(user.uid).get().await()
                val userData = userSnapshot.toObject(User::class.java) ?: return@launch

                db.collection("users").document(user.uid).update(
                    "availableCoins", userData.availableCoins + amount
                ).await()

                _message.value = "Awesome! You earned $amount coins from watching an ad!"
            } catch (e: Exception) {
                _message.value = "Failed to update coins: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = ""
    }
}
