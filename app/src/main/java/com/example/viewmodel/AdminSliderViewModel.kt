package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.SliderImage
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminSliderViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _sliders = MutableStateFlow<List<SliderImage>>(emptyList())
    val sliders: StateFlow<List<SliderImage>> = _sliders
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchSliders()
    }

    fun fetchSliders() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("sliders").get().await()
                val list = snapshot.documents.mapNotNull { it.toObject(SliderImage::class.java) }
                _sliders.value = list
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addSlider(imageUrl: String, webLink: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val id = UUID.randomUUID().toString()
                val slider = SliderImage(id = id, imageUrl = imageUrl, webLink = webLink)
                db.collection("sliders").document(id).set(slider).await()
                fetchSliders()
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSlider(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("sliders").document(id).delete().await()
                fetchSliders()
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
}
