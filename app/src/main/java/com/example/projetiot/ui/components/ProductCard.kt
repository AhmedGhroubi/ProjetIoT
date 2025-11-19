package com.example.projetiot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.projetiot.ui.theme.AppColors

@Composable
fun ProductCard(product: FridgeItem) {
    val daysRemaining = calculateDaysRemaining(product.expiration_date)
    val statusColor = when {
        daysRemaining <= 0 -> AppColors.ErrorRed
        daysRemaining <= 2 -> AppColors.WarningOrange
        else -> AppColors.PrimaryGreenDark
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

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
                    color = AppColors.TextPrimary
                )
                Text(
                    text = "Expire le : ${formatDate(product.expiration_date)}",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            ProductImage(imageUrl = product.imageUrl, contentDescription = product.name)
        }
    }
}

@Composable
private fun ProductImage(imageUrl: String, contentDescription: String) {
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
            model = imageUrl,
            contentDescription = contentDescription,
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