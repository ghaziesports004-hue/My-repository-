package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Transaction
import com.example.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminWalletViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchTransactions()
    }

    fun fetchTransactions() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("transactions").get().await()
                val list = snapshot.documents.mapNotNull { it.toObject(Transaction::class.java) }
                _transactions.value = list.sortedByDescending { it.timestamp }
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTransactionStatus(transaction: Transaction, newStatus: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("transactions").document(transaction.id).update("status", newStatus).await()
                
                // If Accepted, update user wallet
                if (newStatus == "Accepted") {
                    val userSnapshot = db.collection("users").document(transaction.uid).get().await()
                    val user = userSnapshot.toObject(User::class.java)
                    if (user != null) {
                        if (transaction.type == "Deposit") {
                            val newBalance = user.availableCoins + transaction.amount
                            db.collection("users").document(transaction.uid).update("availableCoins", newBalance).await()
                        } else if (transaction.type == "Withdraw") {
                            // Assuming withdraw deductions happen when requested, but if they happen here:
                            // We will assume they are deducted at request time, so we just accept it.
                        }
                    }
                } else if (newStatus == "Rejected") {
                    // If rejected, refund the withdraw amount
                    if (transaction.type == "Withdraw") {
                        val userSnapshot = db.collection("users").document(transaction.uid).get().await()
                        val user = userSnapshot.toObject(User::class.java)
                        if (user != null) {
                            val newBalance = user.winningCoins + transaction.amount
                            db.collection("users").document(transaction.uid).update("winningCoins", newBalance).await()
                        }
                    }
                }
                
                fetchTransactions()
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
}
