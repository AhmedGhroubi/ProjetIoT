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

sealed interface RecipeListUiState {
    object Loading : RecipeListUiState
    data class Success(val recipes: List<RecipeInfo>) : RecipeListUiState
    data class Error(val message: String) : RecipeListUiState
    object Idle : RecipeListUiState
}


// --- VIEWMODEL ---
// Holds the state and business logic for the screen
class ProductListViewModel(private val repository: FridgeRepository) : ViewModel() {

    // Private state that can be changed
    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    // Public, read-only state for the UI to observe
    val uiState: StateFlow<ProductListUiState> = _uiState
    private val _recipeUiState = MutableStateFlow<RecipeListUiState>(RecipeListUiState.Idle)
    val recipeUiState: StateFlow<RecipeListUiState> = _recipeUiState

    init {
        // Load data as soon as the ViewModel is created
        fetchFridgeContents()
        getRecipes()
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
    fun getRecipes() {
        _recipeUiState.value = RecipeListUiState.Loading
        viewModelScope.launch {
            try {
                val recipes = repository.getRecipes()
                _recipeUiState.value = RecipeListUiState.Success(recipes.recipes)
            } catch (e: Exception) {
                _recipeUiState.value = RecipeListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}