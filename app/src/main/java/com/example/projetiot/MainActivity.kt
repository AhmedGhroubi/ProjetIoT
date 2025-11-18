package com.example.projetiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.projetiot.data.FridgeItem
import com.example.projetiot.data.FridgeRepository
import com.example.projetiot.data.ProductListUiState
import com.example.projetiot.data.ProductListViewModel
import com.example.projetiot.data.RecipeInfo
import com.example.projetiot.data.RecipeListUiState
import com.example.projetiot.data.RetrofitClient
import com.example.projetiot.data.calculateDaysRemaining
import com.example.projetiot.data.formatDate

// Data class to represent a navigation item in the bottom bar
data class NavItem(val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {

    private val viewModel: ProductListViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val api = RetrofitClient.api
                val repository = FridgeRepository(api)
                return ProductListViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductListScreen(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(viewModel: ProductListViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val recipeUiState by viewModel.recipeUiState.collectAsState()


    // --- 1. Define the items for the bottom navigation bar ---
    val navigationItems = listOf(
        NavItem(label = "Items", icon = Icons.Default.List),
        NavItem(label = "Recipe", icon = Icons.Default.Fastfood),
        NavItem(label = "Dashboard", icon = Icons.Default.Dashboard)
    )
    var selectedItemIndex by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Items",
                        fontWeight = FontWeight.Bold,
                        color = Color.White // Make title white for contrast
                    )
                },
                actions = {
                    IconButton(onClick = { /* TODO: Handle notification click */ }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White // Make icon white
                        )
                    }
                    IconButton(onClick = { /* TODO: Implement settings logic */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings, // Using Menu as a common settings icon
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                },
                // --- 2. Change the TopAppBar color to green ---
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF27AE60), // A nice green color
                    titleContentColor = Color.White
                )
            )
        },
        // --- 3. Add the Bottom Navigation Bar ---
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
            ) {
                navigationItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedItemIndex == index,
                        onClick = {
                            selectedItemIndex = index
                            // TODO: Add navigation logic here
                        },
                        label = { Text(item.label) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        // Set custom colors for selected/unselected items
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF27AE60),
                            selectedTextColor = Color(0xFF27AE60),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // --- 4. Display content based on the selected tab ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Apply padding from Scaffold
                .systemBarsPadding()
        ) {
            when (selectedItemIndex) {
                0 -> ItemListContent(uiState) // Your existing product list
                1 -> RecipeItemListContent(recipeUiState) // Placeholder for Recipe
                2 -> PlaceholderContent(screenName = "Dashboard") // Placeholder for Dashboard
            }
        }
    }
}

/**
 * A new composable that contains the logic for displaying the list of items.
 * This keeps the main screen cleaner.
 */
@Composable
fun ItemListContent(uiState: ProductListUiState) {
    when (val state = uiState) {
        is ProductListUiState.Loading -> {
            CircularProgressIndicator(modifier = Modifier.wrapContentSize(Alignment.Center))
        }

        is ProductListUiState.Error -> {
            Text(
                text = "Error: ${state.message}",
                modifier = Modifier
                    .wrapContentSize(Alignment.Center)
                    .padding(16.dp),
                color = Color.Red
            )
        }

        is ProductListUiState.Success -> {
            if (state.products.isEmpty()) {
                Text(
                    text = "No products found",
                    modifier = Modifier
                        .wrapContentSize(Alignment.Center)
                        .padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.products) { product ->
                        ProductCard(product)
                    }
                }
            }
        }
    }
}

/**
 * Composable that displays a list of recipes based on the UI state.
 */
@Composable
fun RecipeItemListContent(uiState: RecipeListUiState) {
    when (val state = uiState) {
        is RecipeListUiState.Loading -> {
            CircularProgressIndicator(modifier = Modifier.wrapContentSize(Alignment.Center))
        }

        is RecipeListUiState.Idle -> {
            Text(
                text = "No recipes found",
                modifier = Modifier
                    .wrapContentSize(Alignment.Center)
                    .padding(16.dp)
            )
        }

        is RecipeListUiState.Error -> {
            Text(
                text = "Error: ${state.message}",
                modifier = Modifier
                    .wrapContentSize(Alignment.Center)
                    .padding(16.dp),
                color = Color.Red
            )
        }

        is RecipeListUiState.Success -> {
            if (state.recipes.isEmpty()) {
                Text(
                    text = "No products found",
                    modifier = Modifier
                        .wrapContentSize(Alignment.Center)
                        .padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.recipes) { recipe ->
                        RecipeCard(recipe)
                    }
                }
            }
        }
    }
}


/**
 * A placeholder composable to show for the "Recipe" and "Dashboard" tabs for now.
 */
@Composable
fun PlaceholderContent(screenName: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$screenName Screen",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
    }
}


@Composable
fun ProductCard(product: FridgeItem) {
    val daysRemaining = calculateDaysRemaining(product.expiration_date)
    val statusColor = when {
        daysRemaining <= 0 -> Color(0xFFE74C3C)  // Red - expired
        daysRemaining <= 2 -> Color(0xFFF39C12)  // Orange - urgent
        else -> Color(0xFF27AE60)                 // Green - safe
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status bar
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            // Product info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = product.name.uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34495E)
                )
                Text(
                    text = "Expire le : ${formatDate(product.expiration_date)}",
                    fontSize = 14.sp,
                    color = Color(0xFF8A8A8A),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Product image circle
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .padding(end = 16.dp)
                    .background(
                        color = Color.LightGray,
                        shape = RoundedCornerShape(50)
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = Color.LightGray,
                            shape = RoundedCornerShape(50)
                        ),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun RecipeCard(recipe: RecipeInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = recipe.thumbnail,
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
            )
            Text(
                text = recipe.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }
    }
}