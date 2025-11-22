package com.example.projetiot.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetiot.data.DashboardUiState

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    innerPadding: PaddingValues,
    onRefresh: () -> Unit,
) {

    val isRefreshing = uiState is DashboardUiState.Loading
    val pullRefreshState = rememberPullRefreshState(isRefreshing, onRefresh)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .pullRefresh(pullRefreshState)
    ) {
        when (val state = uiState) {
            is DashboardUiState.Loading -> {
                // The PullRefreshIndicator will be displayed
            }

            is DashboardUiState.Error -> {
                Text(
                    text = state.message,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is DashboardUiState.Success -> {
                val sensorData = state.data.sensorData
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF7F9F9))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        DashboardCard(
                            title = "Température",
                            value = "${sensorData?.temperature?:0.0}°C",
                            icon = Icons.Default.Thermostat,
                            valueColor = Color(0xFF34495E),
                            iconTint = Color(0xFF27AE60)
                        )
                    }
                    item {
                        DashboardCard(
                            title = "Humidité",
                            value = "${sensorData?.humidity?:0.0}%",
                            icon = Icons.Default.WaterDrop,
                            valueColor = Color(0xFF34495E),
                            iconTint = Color(0xFF27AE60)
                        )
                    }
                    item {
                        DashboardCard(
                            title = "Qualité de l'Air",
                            value = "${sensorData?.gas?:0.0}%",
                            icon = Icons.Default.Air,
                            valueColor = Color(0xFF27AE60),
                            iconTint = Color(0xFF27AE60)
                        )
                    }
                    item {
                        CameraCard(imageBase64 = state.data.imageBase64)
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

@Composable
private fun DashboardCard(
    title: String, value: String, icon: ImageVector, valueColor: Color, iconTint: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(48.dp),
                tint = iconTint
            )
            Text(
                text = title,
                modifier = Modifier.padding(top = 8.dp),
                color = Color(0xFF34495E),
                fontSize = 16.sp
            )
            Text(
                text = value,
                modifier = Modifier.padding(top = 4.dp),
                color = valueColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CameraCard(imageBase64: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val imageBytes = android.util.Base64.decode(imageBase64, android.util.Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Vue Intérieure",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "Vue Intérieure",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0x80000000))
                    .padding(8.dp),
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
