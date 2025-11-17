// --- IMPORTS (you will need these new ones) ---
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.collectAsState // <-- Add this import
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.projetiot.data.FridgeItem
import com.example.projetiot.data.FridgeRepository
import com.example.projetiot.data.Product
import com.example.projetiot.data.ProductListUiState
import com.example.projetiot.data.ProductListViewModel
import com.example.projetiot.data.calculateDaysRemaining
import com.example.projetiot.data.formatDate
import kotlinx.coroutines.flow.StateFlow

// --- UPDATED MainActivity ---
class MainActivity : ComponentActivity() {

    // --- This is a simple ViewModel Factory ---
    // A library like Hilt makes this much easier, but this works for now.
    // It teaches the Activity how to create the ViewModel and give it the Repository.
    private val viewModel: ProductListViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val api = RetrofitClient.api
                val repository = FridgeRepository(api)
                return ProductListViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        setContent {
            // Pass the single ViewModel instance to your screen
            ProductListScreen(viewModel = viewModel)
        }
    }
}

// --- UPDATED ProductListScreen ---
// It's now "dumber" - it just shows what the ViewModel tells it to.
@Composable
fun ProductListScreen(viewModel: ProductListViewModel) {
    // Collect the state from the ViewModel
    // This is lifecycle-aware and survives screen rotation
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        // Handle the state
        when (val state = uiState) {
            is ProductListUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is ProductListUiState.Error -> {
                Text(
                    text = "Error: ${state.message}",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    color = Color.Red
                )
            }
            is ProductListUiState.Success -> {
                if (state.products.isEmpty()) {
                    Text(
                        text = "No products found",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.products) { product ->
                            ProductCard(product)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: FridgeItem) { // Renamed x0 to product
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
                        .background( // Use a background for the shape
                            color = Color.LightGray,
                            shape = RoundedCornerShape(50)
                        ),
                    contentScale = ContentScale.Crop // Use Crop to fill the circle
                )
            }
        }
    }
}