package com.example.andoridnewsapp.ui.home

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val scope = rememberCoroutineScope()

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
                topBarTitle = ""
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (recommendedProducts.isNotEmpty()) {
                RecommendedProductsSection(products = recommendedProducts) { product ->
                    currentUser?.let {
                        scope.launch {
                            shoppingViewModel.insert(product, it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendedProductsSection(products: List<Product>, onScrapClick: (Product) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "회원님을 위한 추천 상품",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                ProductCard(product = product, onScrapClick = onScrapClick)
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onScrapClick: (Product) -> Unit) {
    val context = LocalContext.current
    var isScrapped by remember { mutableStateOf(false) } // In a real app, this would come from a ViewModel

    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable {
                product.link.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(intent)
                }
            },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.height(160.dp)) {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            IconButton(
                onClick = {
                    isScrapped = !isScrapped
                    onScrapClick(product)
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = if (isScrapped) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Scrap",
                    tint = if (isScrapped) MaterialTheme.colorScheme.primary else Color.White
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = product.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${product.lprice}원",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
