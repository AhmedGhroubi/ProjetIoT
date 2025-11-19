package com.example.projetiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope // NÉCESSAIRE POUR LA COROUTINE DU SNACKBAR
import androidx.compose.ui.Modifier
import com.example.projetiot.data.FridgeRepository
import com.example.projetiot.data.ProductListViewModel
import com.example.projetiot.data.ProductListUiState
import com.example.projetiot.data.RetrofitClient
import com.example.projetiot.data.RecipeInfo
import com.example.projetiot.data.calculateDaysRemaining
import com.example.projetiot.ui.components.AppHeader // NÉCESSAIRE POUR AppHeader
import com.example.projetiot.ui.screens.DashboardScreen
import com.example.projetiot.ui.screens.ItemListContent
import com.example.projetiot.ui.screens.RecipeDetailScreen
import com.example.projetiot.ui.screens.RecipeItemListContent
import com.example.projetiot.ui.theme.FridgeAppTheme
import kotlinx.coroutines.launch // NÉCESSAIRE POUR LA COROUTINE DU SNACKBAR

// --- FACTORY ET ACTIVITY ---

class ProductListViewModelFactory : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductListViewModel::class.java)) {
            val repository = FridgeRepository(RetrofitClient.api)
            @Suppress("UNCHECKED_CAST")
            return ProductListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: ProductListViewModel by viewModels { ProductListViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FridgeAppTheme {
                ProductListScreen(viewModel = viewModel)
            }
        }
    }
}

// --- PRODUCT LIST SCREEN ---

@Composable
fun ProductListScreen(viewModel: ProductListViewModel) {
    var selectedItemIndex by remember { mutableIntStateOf(0) }
    var selectedRecipeForDetail by remember { mutableStateOf<RecipeInfo?>(null) }

    val uiState by viewModel.uiState.collectAsState()
    val recipeUiState by viewModel.recipeUiState.collectAsState()

    val scope = rememberCoroutineScope() // Scope pour le Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val recipeDetail = selectedRecipeForDetail

    // 🚨 LOGIQUE CORRIGÉE POUR GÉRER TOUS LES ÉTATS
    val showExpiringItemsSnackbar: () -> Unit = {

        // 1. Déterminer le message et l'état
        val (message, hasExpiringItems) = when (val state = uiState) {
            is ProductListUiState.Success -> {
                val expiringItems = state.products
                    .filter { calculateDaysRemaining(it.expiration_date) < 3 && calculateDaysRemaining(it.expiration_date) >= 0 }

                val msg = if (expiringItems.isNotEmpty()) {
                    if (expiringItems.size == 1) {
                        "Attention, 1 article expire bientôt : ${expiringItems.first().name}."
                    } else {
                        "Attention, ${expiringItems.size} articles expirent bientôt !"
                    }
                } else {
                    "Aucun article n'expire dans les 3 prochains jours."
                }
                Pair(msg, expiringItems.isNotEmpty())
            }
            // 🚨 CAS AJOUTÉS : L'affichage se fait même si ce n'est pas Success
            ProductListUiState.Loading -> Pair("Veuillez patienter, les données du frigo sont en cours de chargement...", false)
            is ProductListUiState.Error -> Pair("Erreur : Le serveur est inaccessible. Impossible de vérifier les dates d'expiration.", false)
        }

        // 2. Lancer la coroutine du Snackbar
        scope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (hasExpiringItems) "VOIR" else null, // Affiche VOIR uniquement si succès ET articles
                duration = SnackbarDuration.Short
            )
        }
    }

    // --- STRUCTURE DE L'ÉCRAN ---

    if (recipeDetail != null) {
        RecipeDetailScreen(
            recipe = recipeDetail,
            onBack = { selectedRecipeForDetail = null }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = { AppHeader(onNotificationClick = showExpiringItemsSnackbar) },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                // ... (Code de NavigationBar inchangé)
                NavigationBar {
                    listOf("Items", "Recipe", "Dashboard").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedItemIndex == index,
                            onClick = { selectedItemIndex = index },
                            icon = {
                                Icon(
                                    imageVector = when (index) {
                                        0 -> Icons.Filled.List
                                        1 -> Icons.Filled.Fastfood
                                        else -> Icons.Filled.Dashboard
                                    },
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (selectedItemIndex) {
                    0 -> ItemListContent(uiState)
                    1 -> RecipeItemListContent(
                        recipeUiState = recipeUiState,
                        onDetailsClick = { recipe -> selectedRecipeForDetail = recipe }
                    )
                    2 -> DashboardScreen()
                }
            }
        }
    }
}