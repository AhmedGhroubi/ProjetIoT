package com.example.projetiot.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface RecipeListUiState {
    object Loading : RecipeListUiState
    data class Success(val recipes: List<RecipeInfo>) : RecipeListUiState
    data class Error(val message: String) : RecipeListUiState
    object Idle : RecipeListUiState
}

class RecipeViewModel(private val repository: FridgeRepository) : ViewModel() {

    private val _recipeUiState = MutableStateFlow<RecipeListUiState>(RecipeListUiState.Idle)
    val recipeUiState: StateFlow<RecipeListUiState> = _recipeUiState

    init {
        getRecipes()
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
    fun refreshRecipes(){
        getRecipes()
    }
}
