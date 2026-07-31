package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            fetchUserData(firebaseUser.uid)
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    private fun fetchUserData(uid: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val snapshot = db.collection("users").document(uid).get().await()
                if (snapshot.exists()) {
                    var user = snapshot.toObject(User::class.java)
                    if (user != null) {
                        if (user.checkIsAdmin && !user.isAdmin) {
                            user = user.copy(isAdmin = true)
                            db.collection("users").document(uid).update("isAdmin", true)
                        }
                        _currentUser.value = user
                        if (user.isBanned) {
                            _authState.value = AuthState.Banned(user.banReason)
                        } else {
                            _authState.value = AuthState.Authenticated(user)
                        }
                    } else {
                        _authState.value = AuthState.Unauthenticated
                    }
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to fetch user")
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email, pass).await()
                fetchUserData(result.user!!.uid)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(email: String, pass: String, username: String, deviceId: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Check if device is banned
                val bannedDevices = db.collection("banned_devices").document(deviceId).get().await()
                if (bannedDevices.exists()) {
                    _authState.value = AuthState.Error("This device has been banned from registering new accounts.")
                    return@launch
                }

                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = result.user!!.uid
                val isAdmin = email.lowercase() == "admin@fsbattle.com" || email.lowercase() == "muhammadhassangamingffpl@gmail.com"
                val newUser = User(uid = uid, email = email, username = username, isAdmin = isAdmin, deviceId = deviceId)
                db.collection("users").document(uid).set(newUser).await()
                fetchUserData(uid)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }
    
    fun logout() {
        auth.signOut()
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
    }
    
    fun resetAuthState() {
        if (_currentUser.value != null) {
            if (_currentUser.value?.isBanned == true) {
                _authState.value = AuthState.Banned(_currentUser.value!!.banReason)
            } else {
                _authState.value = AuthState.Authenticated(_currentUser.value!!)
            }
        } else {
            _authState.value = AuthState.Idle
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    object Unauthenticated : AuthState()
    data class Banned(val reason: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
