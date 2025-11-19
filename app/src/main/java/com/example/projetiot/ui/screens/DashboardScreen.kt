package com.example.projetiot.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetiot.R
import com.example.projetiot.ui.theme.AppColors.PrimaryGreen

// Modèle de données pour les cartes du Dashboard
data class DashboardItem(
    val title: String,
    val value: String,
    val icon: Painter,
    val valueColor: Color = Color(0xFF27AE60)
)

@Composable
fun DashboardScreen() {
    // Les données du Dashboard sont statiques ici. Elles devraient venir d'un ViewModel.
    val dashboardItems = listOf(
        DashboardItem(
            title = "Température",
            value = "4°C",
            icon = painterResource(id = R.drawable.ic_thermometer_24), // Assurez-vous d'avoir cet icône
            valueColor = Color(0xFF34495E)
        ),
        DashboardItem(
            title = "Statut Porte",
            value = "Fermée",
            icon = painterResource(id = R.drawable.ic_door_closed_24), // Assurez-vous d'avoir cet icône
        ),
        DashboardItem(
            title = "Qualité de l'Air",
            value = "Normale",
            icon = painterResource(id = R.drawable.ic_air_24), // Assurez-vous d'avoir cet icône
        ),
        // Remplacer l'image par une vraie vue caméra si disponible
        DashboardItem(
            title = "Vue Intérieure",
            value = "Caméra OK",
            icon = painterResource(id = R.drawable.ic_camera_placeholder_24), // Assurez-vous d'avoir cet icône
        )
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(dashboardItems.size) { index ->
            DashboardCard(item = dashboardItems[index])
        }
    }
}

@Composable
fun DashboardCard(item: DashboardItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(48.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(PrimaryGreen)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.title, color = Color(0xFF34495E))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = item.valueColor // Utilise la couleur spécifique (ex: noir pour Temp, vert pour Statut)
            )
        }
    }
}