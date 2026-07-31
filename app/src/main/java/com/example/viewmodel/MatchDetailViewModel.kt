package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Match
import com.example.model.Registration
import com.example.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MatchDetailViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message
    
    private val _hasJoined = MutableStateFlow(false)
    val hasJoined: StateFlow<Boolean> = _hasJoined
    
    fun checkIfJoined(matchId: String) {
        viewModelScope.launch {
            val user = auth.currentUser ?: return@launch
            try {
                val snapshot = db.collection("registrations")
                    .whereEqualTo("matchId", matchId)
                    .whereEqualTo("userId", user.uid)
                    .get().await()
                
                _hasJoined.value = !snapshot.isEmpty
            } catch (e: Exception) {
            }
        }
    }

    fun joinMatch(match: Match, gameId: String, uid: String, teamName: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = auth.currentUser ?: return@launch
                val userSnapshot = db.collection("users").document(user.uid).get().await()
                val userData = userSnapshot.toObject(User::class.java) ?: return@launch

                if (userData.availableCoins < match.entryFee) {
                    _message.value = "Insufficient available coins!"
                    return@launch
                }
                
                // Double check if already joined
                val regSnapshot = db.collection("registrations")
                    .whereEqualTo("matchId", match.id)
                    .whereEqualTo("userId", user.uid)
                    .get().await()
                    
                if (!regSnapshot.isEmpty) {
                    _message.value = "Already Joined!"
                    _hasJoined.value = true
                    return@launch
                }

                // Deduct coins
                db.collection("users").document(user.uid).update(
                    "availableCoins", userData.availableCoins - match.entryFee,
                    "totalMatches", userData.totalMatches + 1
                ).await()

                val regId = UUID.randomUUID().toString()
                val registration = Registration(
                    id = regId,
                    matchId = match.id,
                    userId = user.uid,
                    gameId = gameId,
                    teamName = teamName
                )
                db.collection("registrations").document(regId).set(registration).await()
                
                _hasJoined.value = true
                _message.value = "Joined successfully! Fee deducted."
            } catch (e: Exception) {
                _message.value = "Failed to join: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = ""
    }
}
