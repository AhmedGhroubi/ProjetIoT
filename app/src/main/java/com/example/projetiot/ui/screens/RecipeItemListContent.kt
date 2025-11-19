package com.example.projetiot.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projetiot.data.RecipeInfo
import com.example.projetiot.data.RecipeListUiState
import com.example.projetiot.ui.components.RecipeCard

@Composable
fun RecipeItemListContent(
    recipeUiState: RecipeListUiState,
    onDetailsClick: (RecipeInfo) -> Unit // Gère le clic Détails
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (recipeUiState) {
            is RecipeListUiState.Loading -> CircularProgressIndicator()
            is RecipeListUiState.Error -> Text("Erreur de chargement des recettes: ${recipeUiState.message}")
            is RecipeListUiState.Idle -> Text("Chargement...")
            is RecipeListUiState.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    items(recipeUiState.recipes) { recipe ->
                        // Passe l'action de navigation à la carte
                        RecipeCard(recipe = recipe, onDetailsClick = onDetailsClick)
                    }
                }
            }
        }
    }
}