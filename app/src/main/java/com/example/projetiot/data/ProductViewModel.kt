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

class ProductViewModel(private val repository: FridgeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    val uiState: StateFlow<ProductListUiState> = _uiState

    init {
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

    fun refreshProducts() {
        fetchFridgeContents()
    }
}