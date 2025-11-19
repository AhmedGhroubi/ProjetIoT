package com.example.projetiot.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.projetiot.data.ProductListUiState
import com.example.projetiot.ui.components.ProductCard



@Composable
fun SimpleErrorMessage(message: String) { // Renamed/re-implemented ErrorMessage for this example
    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.Center)
    ) {
        Text(text = "Error: $message", color = Color.Red)
    }
}


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ItemListScreen(
    uiState: ProductListUiState,
    onRefresh: () -> Unit,
    innerPadding: PaddingValues
) {
    val isRefreshing = uiState is ProductListUiState.Loading
    val pullRefreshState = rememberPullRefreshState(isRefreshing, onRefresh)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .systemBarsPadding()
            .pullRefresh(pullRefreshState)
    ) {
        when (val state = uiState) {
            is ProductListUiState.Loading -> {

            }

            is ProductListUiState.Error -> {
                SimpleErrorMessage(message = state.message)
            }

            is ProductListUiState.Success -> {
                if (state.products.isEmpty()) {
                    EmptyMessage(message = "No products found")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.products) { product ->
                            ProductCard(product = product)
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
