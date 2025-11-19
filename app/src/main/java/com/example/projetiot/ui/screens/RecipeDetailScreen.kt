package com.example.projetiot.ui.screens


import androidx.compose.foundation.layout.*
// ... other imports
import androidx.compose.material3.* // Keep this import
import androidx.compose.runtime.Composable
// ...

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetiot.data.RecipeInfo
import com.example.projetiot.ui.theme.AppColors.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipe: RecipeInfo,
    onBack: () -> Unit // Action pour revenir en arrière
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe.title, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // CARTE 1: INGRÉDIENTS
            DetailCard(title = "Ingrédients", content = recipe.description)

            // CARTE 2: PRÉPARATION (simulée ici, car le modèle RecipeInfo n'a pas de champ dédié)
            DetailCard(
                title = "Préparation",
                content = "1. Mettre tous les ingrédients dans un bol et mélanger.\n2. Faire cuire à feu moyen pendant 10 minutes.\n3. Servir chaud." // Ceci devrait venir du modèle de données réel
            )

            // Bouton pour aller à la source
            recipe.source_url?.let { url ->
                OutlinedButton(
                    onClick = { /* TODO: Ouvrir l'URL dans un navigateur */ },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Voir la Recette Complète (Source)")
                }
            }
        }
    }
}

@Composable
private fun DetailCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF34495E)
            )
        }
    }
}