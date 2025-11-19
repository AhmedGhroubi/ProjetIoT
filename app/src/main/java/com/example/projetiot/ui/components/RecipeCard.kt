package com.example.projetiot.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetiot.data.RecipeInfo
import com.example.projetiot.ui.theme.AppColors.PrimaryGreen

@Composable
fun RecipeCard(recipe: RecipeInfo, onDetailsClick: (RecipeInfo) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Nom de la recette
            Text(
                text = recipe.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF34495E)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description/Ingrédients
            Text(
                // La description du modèle RecipeInfo est utilisée ici comme liste d'ingrédients
                text = "Ingrédients : ${recipe.description.take(100)}...",
                fontSize = 14.sp,
                color = Color.Gray
            )

            // Bouton Détails (aligné à droite)
            Button(
                onClick = { onDetailsClick(recipe) },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen
                )
            ) {
                Text("Détails")
            }
        }
    }
}