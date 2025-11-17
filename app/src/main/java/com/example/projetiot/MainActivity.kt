package com.example.projetiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import com.google.gson.annotations.SerializedName

// Data classes
data class Product(
    val _id: String,
    val name: String,
    val expiration_date: String,
    val confidence: Double,
    val is_approximate: Boolean,
    val imageUrl: String
)

data class FridgeResponse(
    val count: Int,
    val items: List<Product>
)

// Retrofit API interface
interface FridgeApi {
    @GET("api/fridge-contents")
    suspend fun getFridgeContents(): FridgeResponse
}

// Retrofit singleton
object RetrofitClient {
    private const val BASE_URL = "http://10.24.48.97:5001/"

    val api: FridgeApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FridgeApi::class.java)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        setContent {
            ProductListScreen()
        }
    }
}

@Composable
fun ProductListScreen() {
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = RetrofitClient.api.getFridgeContents()
                products = response.items
                isLoading = false
            } catch (e: Exception) {
                error = e.message ?: "Unknown error"
                isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            error != null -> {
                Text(
                    text = "Error: $error",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    color = Color.Red
                )
            }
            products.isEmpty() -> {
                Text(
                    text = "No products found",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(products) { product ->
                        ProductCard(product)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product) {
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
                        .size(60.dp)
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

fun calculateDaysRemaining(expirationDate: String): Int {
    return try {
        val dateString = expirationDate.split("(")[0].trim()
        // Parse ISO format manually for API 24 compatibility
        val parts = dateString.split("T")[0].split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val day = parts[2].toInt()

        val calendar = java.util.Calendar.getInstance()
        val expCalendar = java.util.Calendar.getInstance()
        expCalendar.set(year, month - 1, day)

        val diffMs = expCalendar.timeInMillis - calendar.timeInMillis
        val days = (diffMs / (1000 * 60 * 60 * 24)).toInt()
        days
    } catch (e: Exception) {
        -1
    }
}

fun formatDate(expirationDate: String): String {
    return try {
        val dateString = expirationDate.split("(")[0].trim()
        // Parse ISO format manually for API 24 compatibility
        val parts = dateString.split("T")[0].split("-")
        val year = parts[0]
        val month = parts[1]
        val day = parts[2]
        "$day/$month/$year"
    } catch (e: Exception) {
        expirationDate
    }
}