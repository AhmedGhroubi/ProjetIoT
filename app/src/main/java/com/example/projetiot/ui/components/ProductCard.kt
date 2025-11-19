package com.example.projetiot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projetiot.data.FridgeItem
import com.example.projetiot.data.calculateDaysRemaining
import com.example.projetiot.data.formatDate

@Composable
fun ProductCard(product: FridgeItem) {
    // Calcule les jours restants pour déterminer la couleur de la carte/texte
    val daysRemaining = calculateDaysRemaining(product.expiration_date)

    val indicatorColor = when {
        daysRemaining < 0 -> Color(0xFFE74C3C) // Rouge : Expiré
        daysRemaining <= 3 -> Color(0xFFF39C12) // Orange : Bientôt expiré
        else -> Color(0xFF2ECC71) // Vert : Bon
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Image du Produit (Utilise Coil pour le chargement asynchrone)
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(4.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Nom et Statut
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF34495E)
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Texte du statut d'expiration
                Text(
                    text = formatDate(product.expiration_date),
                    fontSize = 14.sp,
                    color = indicatorColor,
                    fontWeight = FontWeight.Medium
                )
            }

            // 3. Indicateur Visuel (Le point de couleur)
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color = indicatorColor, shape = RoundedCornerShape(50))
            )
        }
    }
}