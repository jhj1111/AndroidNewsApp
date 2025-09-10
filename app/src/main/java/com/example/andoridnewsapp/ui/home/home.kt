package com.example.andoridnewsapp.ui.home

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.andoridnewsapp.TopBarNav
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.search.ShoppingViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    shoppingViewModel: ShoppingViewModel,
    onClick: () -> Unit,
) {
    val currentUser by userViewModel.currentUser.collectAsState()
    val recommendedProducts by shoppingViewModel.recommendedProducts.collectAsState()

    LaunchedEffect(currentUser) {
        currentUser?.let {
            shoppingViewModel.fetchRecommendedProducts(it.userId)
        }
    }

    Scaffold(
        topBar = {
            TopBarNav(
                navController = navController,
                userViewModel = userViewModel,
                topBarTitle = "쇼핑 검색 앱"
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (recommendedProducts.isNotEmpty()) {
                RecommendedProductsSection(products = recommendedProducts)
            }
            // You can add more content to the home screen here
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(text = "Home Screen Content")
            }
        }
    }
}

@Composable
fun RecommendedProductsSection(products: List<Product>) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "회원님을 위한 추천 상품",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(products) { product ->
                ProductCard(product = product)
            }
        }
    }
}

@Composable
fun ProductCard(product: Product) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable {
                product.link.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(intent)
                }
            },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                modifier = Modifier
                    .height(120.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${product.lprice}원",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
