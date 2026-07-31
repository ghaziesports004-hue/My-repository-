package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminUserViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchUsers()
    }

    fun fetchUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("users").get().await()
                val list = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
                _users.value = list
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun banUser(uid: String, reason: String, deviceId: String, banDevice: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("users").document(uid).update(
                    "isBanned", true,
                    "banReason", reason
                ).await()
                
                if (banDevice && deviceId.isNotBlank()) {
                    val data = hashMapOf("reason" to reason, "uid" to uid)
                    db.collection("banned_devices").document(deviceId).set(data).await()
                }
                
                fetchUsers()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun unbanUser(uid: String, deviceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("users").document(uid).update(
                    "isBanned", false,
                    "banReason", ""
                ).await()
                
                if (deviceId.isNotBlank()) {
                    db.collection("banned_devices").document(deviceId).delete().await()
                }
                
                fetchUsers()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteUser(uid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("users").document(uid).delete().await()
                fetchUsers()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
