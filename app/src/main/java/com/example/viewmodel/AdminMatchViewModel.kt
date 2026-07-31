package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Match
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminMatchViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _matches = MutableStateFlow<List<Match>>(emptyList())
    val matches: StateFlow<List<Match>> = _matches
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchMatches()
    }

    fun fetchMatches() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("matches").get().await()
                val list = snapshot.documents.mapNotNull { it.toObject(Match::class.java) }
                _matches.value = list
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addMatch(
        title: String,
        categoryId: String,
        imageUrl: String,
        mapName: String,
        matchTime: Long,
        mode: String,
        minSlots: Int,
        maxPlayers: Int,
        entryFee: Int,
        killReward: Int,
        matchRules: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val id = UUID.randomUUID().toString()
                val match = Match(
                    id = id,
                    title = title,
                    categoryId = categoryId,
                    imageUrl = imageUrl,
                    mapName = mapName,
                    matchTime = matchTime,
                    mode = mode,
                    minSlots = minSlots,
                    maxPlayers = maxPlayers,
                    entryFee = entryFee,
                    killReward = killReward,
                    matchRules = matchRules
                )
                db.collection("matches").document(id).set(match).await()
                fetchMatches()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteMatch(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("matches").document(id).delete().await()
                fetchMatches()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
