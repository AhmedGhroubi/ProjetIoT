package com.example.projetiot.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.projetiot.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    notifications: List<String>,
    hasUnreadNotifications: Boolean,
    onNotificationItemClick: (String) -> Unit,
    onNotificationIconClick: () -> Unit,
    onNotificationsDismiss: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        },
        actions = {
            Box {
                IconButton(onClick = {
                    onNotificationIconClick()
                    showMenu = !showMenu
                }) {
                    BadgedBox(badge = { if (hasUnreadNotifications) Badge() }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = {
                        showMenu = false
                        onNotificationsDismiss()
                    }
                ) {
                    if (notifications.isNotEmpty()) {
                        notifications.forEach { notification ->
                            DropdownMenuItem(
                                text = { Text(notification) },
                                onClick = {
                                    showMenu = false
                                    onNotificationItemClick(notification)
                                }
                            )
                        }
                    } else {
                        DropdownMenuItem(
                            text = { Text("No new notifications") },
                            enabled = false,
                            onClick = {}
                        )
                    }
                }
            }
            IconButton(onClick = { /* Handle settings */ }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AppColors.PrimaryGreen,
            titleContentColor = Color.White
        )
    )
}
