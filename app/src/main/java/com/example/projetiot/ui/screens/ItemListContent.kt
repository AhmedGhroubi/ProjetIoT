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
import com.example.projetiot.data.ProductListUiState
import com.example.projetiot.ui.components.ProductCard

@Composable
fun ItemListContent(uiState: ProductListUiState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (uiState) {
            is ProductListUiState.Loading -> CircularProgressIndicator()
            is ProductListUiState.Error -> Text("Erreur de chargement: ${uiState.message}")
            is ProductListUiState.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    items(uiState.products) { product ->
                        ProductCard(product)
                    }
                }
            }
        }
    }
}