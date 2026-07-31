package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Category
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminCategoryViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchCategories()
    }

    fun fetchCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("categories").get().await()
                val list = snapshot.documents.mapNotNull { it.toObject(Category::class.java) }
                _categories.value = list
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addCategory(name: String, imageUrl: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val id = UUID.randomUUID().toString()
                val category = Category(id = id, name = name, imageUrl = imageUrl)
                db.collection("categories").document(id).set(category).await()
                fetchCategories()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("categories").document(id).delete().await()
                fetchCategories()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
