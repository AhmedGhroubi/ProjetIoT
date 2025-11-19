package com.example.projetiot.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHeader(onNotificationClick: () -> Unit) {
    TopAppBar(
        title = {
            Text("Smart Fridge", color = Color.White)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF27AE60) // Couleur du thème (PrimaryGreen)
        ),

        actions = {
            IconButton(onClick = onNotificationClick) {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White
                )
            }
        }
    )
}