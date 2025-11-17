package com.example.projetiot.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface ProductListUiState {
    object Loading : ProductListUiState
    data class Success(val products: List<FridgeItem>) : ProductListUiState
    data class Error(val message: String) : ProductListUiState
}

// --- VIEWMODEL ---
// Holds the state and business logic for the screen
class ProductListViewModel(private val repository: FridgeRepository) : ViewModel() {

    // Private state that can be changed
    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    // Public, read-only state for the UI to observe
    val uiState: StateFlow<ProductListUiState> = _uiState

    init {
        // Load data as soon as the ViewModel is created
        fetchFridgeContents()
    }

    fun fetchFridgeContents() {
        _uiState.value = ProductListUiState.Loading
        viewModelScope.launch {
            try {
                val response = repository.getFridgeContents()
                _uiState.value = ProductListUiState.Success(response.items)
            } catch (e: Exception) {
                _uiState.value = ProductListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}