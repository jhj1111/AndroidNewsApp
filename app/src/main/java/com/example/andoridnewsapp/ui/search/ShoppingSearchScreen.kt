package com.example.andoridnewsapp.ui.search

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.example.andoridnewsapp.TopBarNav
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.home.ProductCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingSearchScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    shoppingSearchViewModel: ShoppingViewModel,
    modifier: Modifier = Modifier,
    query: String,
) {
    val scope = rememberCoroutineScope()
    val currentUser by userViewModel.currentUser.collectAsState()
    val sortOption by shoppingSearchViewModel.sortOption.collectAsState()
    val lazyPagingItems = shoppingSearchViewModel.shoppingPagingFlow.collectAsLazyPagingItems()
    val relatedProducts by shoppingSearchViewModel.relatedProducts.collectAsState()
    val currentSearchId = remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(query, currentUser) {
        if (currentUser != null) {
            currentSearchId.value = shoppingSearchViewModel.searchArticles(query, userId = currentUser?.userId)
            Log.d("ShoppingSearchScreen", "LaunchedEffect searchId: ${currentSearchId.value}")
        }
    }

    Scaffold(
        topBar = {
            TopBarNav(
                navController = navController,
                userViewModel = userViewModel,
                topBarTitle = "쇼핑 검색"
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text(
                text = "'${query}' 검색 결과",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp),
                maxLines = 1,
            )
            SortOptions(
                selectedSort = sortOption,
                onSortSelected = { newSort ->
                    shoppingSearchViewModel.setSortOption(newSort)
                }
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (relatedProducts.isNotEmpty()) {
                    item {
                        RelatedProductsSection(products = relatedProducts)
                    }
                }

                items(
                    count = lazyPagingItems.itemCount,
                    key = lazyPagingItems.itemKey { it.link },
                ) { index ->
                    val item = lazyPagingItems[index]
                    if (item != null) {
                        SearcedItem(
                            article = item,
                            currentUser = currentUser,
                            onClick = { product, user ->
                                scope.launch {
                                    val productId = if (user != null) shoppingSearchViewModel.insert(product, user) else null

                                    Log.d("ShoppingSearchScreen", "onClick currentSearchId: ${currentSearchId.value}")
                                    Log.d("ShoppingSearchScreen", "onClick product: ${product.productId}")
                                    currentSearchId.value?.let { searchId ->
                                        if (productId != null && user != null) {
                                            shoppingSearchViewModel.recordSearchClick(
                                                searchId.toInt(),
                                                productId.toInt(),
                                                user.userId
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                lazyPagingItems.loadState.apply {
                    when {
                        refresh is LoadState.Loading -> {
                            item {
                                Box(modifier = Modifier.fillParentMaxSize()) {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                }
                            }
                        }
                        append is LoadState.Loading -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                }
                            }
                        }
                        refresh is LoadState.Error -> {
                            item { Text("Error: ${(refresh as LoadState.Error).error.message}") }
                        }
                        append is LoadState.Error -> {
                            item { Text("Error: ${(append as LoadState.Error).error.message}") }
                        }
                        refresh is LoadState.NotLoading && lazyPagingItems.itemCount == 0 -> {
                            item {
                                Box(modifier = Modifier.fillParentMaxSize()) {
                                    Text("검색 결과가 없습니다.", modifier = Modifier.align(Alignment.Center))
                                }
                            }
                        }
                    }
                }
            }


        }
    }
}

@Composable
fun RelatedProductsSection(products: List<Product>) {

    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "이 검색어로 많이 본 상품",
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
fun SortOptions(selectedSort: String, onSortSelected: (String) -> Unit) {
    val sortOptions = mapOf(
        "sim" to "관련도순",
        "date" to "날짜순",
        "asc" to "가격낮은순",
//        "desc" to "가격높은순"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sortOptions.forEach { (key, value) ->
            Button(
                onClick = { onSortSelected(key) },
                enabled = selectedSort != key
            ) {
                Text(value)
            }
        }
    }
}


@Composable
fun SearcedItem(article: Product, currentUser: User?, onClick: (Product, User?) -> Unit) { // ItemsDto는 API 응답의 개별 기사 항목 DTO
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                article.link.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(intent)
                }
            },
        onClick = { onClick(article, currentUser) },
        shape = MaterialTheme.shapes.medium,
        border = CardDefaults.outlinedCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            val title = HtmlCompat.fromHtml(article.title, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = article.image,
                contentDescription = title, // 접근성을 위해 contentDescription 설정
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "최저가: ${article.lprice}원",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}