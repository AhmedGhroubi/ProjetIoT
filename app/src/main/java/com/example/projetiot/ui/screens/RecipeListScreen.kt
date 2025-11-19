package com.example.projetiot.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projetiot.data.RecipeListUiState
import com.example.projetiot.ui.components.RecipeCard

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun RecipeListScreen(
    uiState: RecipeListUiState,
    onRefresh: () -> Unit,
    innerPadding: PaddingValues
) {
    val isRefreshing = uiState is RecipeListUiState.Loading
    val pullRefreshState = rememberPullRefreshState(isRefreshing, onRefresh)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .systemBarsPadding()
            .pullRefresh(pullRefreshState)
    ) {
        when (val state = uiState) {
            is RecipeListUiState.Loading -> {
                // Handled by PullRefreshIndicator
            }

            is RecipeListUiState.Idle -> {
                EmptyMessage(message = "No recipes found")
            }

            is RecipeListUiState.Error -> {
                ErrorMessage(message = state.message)
            }

            is RecipeListUiState.Success -> {
                if (state.recipes.isEmpty()) {
                    EmptyMessage(message = "No recipes found")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.recipes) { recipe ->
                            RecipeCard(recipe = recipe)
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}