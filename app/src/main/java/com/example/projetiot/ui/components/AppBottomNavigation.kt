package com.example.projetiot.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.projetiot.ui.theme.AppColors

@Composable
fun AppBottomNavigation(selectedItemIndex: Int, onItemSelected: (Int) -> Unit) {
    val navigationItems = listOf(
        NavItem(label = "Items", icon = Icons.AutoMirrored.Filled.List),
        NavItem(label = "Recipe", icon = Icons.Default.Fastfood),
        NavItem(label = "Dashboard", icon = Icons.Default.Dashboard)
    )

    NavigationBar(containerColor = Color.White) {
        navigationItems.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItemIndex == index,
                onClick = { onItemSelected(index) },
                label = { Text(item.label) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppColors.PrimaryGreen,
                    selectedTextColor = AppColors.PrimaryGreen,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}