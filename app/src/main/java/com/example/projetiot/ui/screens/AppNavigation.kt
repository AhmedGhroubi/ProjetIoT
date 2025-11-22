package com.example.projetiot.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.projetiot.data.DashboardViewModel
import com.example.projetiot.data.ProductViewModel
import com.example.projetiot.data.RecipeViewModel
import com.example.projetiot.ui.components.AppBottomNavigation
import com.example.projetiot.ui.components.AppTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    productViewModel: ProductViewModel,
    recipeViewModel: RecipeViewModel,
    dashboardViewModel: DashboardViewModel
) {
    val uiState by productViewModel.uiState.collectAsState()
    val recipeUiState by recipeViewModel.recipeUiState.collectAsState()
    val dashboardUiState by dashboardViewModel.uiState.collectAsState()
    val notifications by dashboardViewModel.notifications.collectAsState()
    val hasUnreadNotifications by dashboardViewModel.hasUnreadNotifications.collectAsState()

    var selectedItemIndex by remember { mutableIntStateOf(0) }

    val title = when (selectedItemIndex) {
        0 -> "Products"
        1 -> "Recipes"
        2 -> "Dashboard"
        else -> "ProjetIoT"
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                notifications = notifications.map { notification ->
                    val time = timeFormatter.format(Date(notification.timestamp))
                    "$time - ${notification.title}: ${notification.message}"
                },
                hasUnreadNotifications = hasUnreadNotifications,
                onNotificationItemClick = { message ->
                    val notification = notifications.firstOrNull { "${it.title}: ${it.message}" == message }
                    if (notification != null) {
                        dashboardViewModel.markNotificationAsRead(notification)
                    }
                },
                onNotificationIconClick = { dashboardViewModel.checkForAlerts() },
                onNotificationsDismiss = { dashboardViewModel.clearAllNotifications() }
            )
        },
        bottomBar = {
            AppBottomNavigation(
                selectedItemIndex = selectedItemIndex,
                onItemSelected = { selectedItemIndex = it }
            )
        }
    ) { innerPadding ->
        when (selectedItemIndex) {
            0 -> ItemListScreen(
                uiState = uiState,
                onRefresh = { productViewModel.refreshProducts() },
                innerPadding = innerPadding
            )

            1 -> RecipeListScreen(
                uiState = recipeUiState,
                onRefresh = { recipeViewModel.refreshRecipes() },
                innerPadding = innerPadding
            )

            2 -> DashboardScreen(
                uiState = dashboardUiState,
                onRefresh = { dashboardViewModel.fetchLatestData() },
                innerPadding = innerPadding
            )
        }
    }
}

@Composable
fun ErrorMessage(message: String) {
    Box(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error: $message",
            modifier = androidx.compose.ui.Modifier
                .wrapContentSize(Alignment.Center)
                .padding(16.dp),
            color = Color.Red
        )
    }
}

@Composable
fun EmptyMessage(message: String) {
    Box(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            modifier = androidx.compose.ui.Modifier
                .wrapContentSize(Alignment.Center)
                .padding(16.dp),
            color = com.example.projetiot.ui.theme.AppColors.TextSecondary
        )
    }
}
