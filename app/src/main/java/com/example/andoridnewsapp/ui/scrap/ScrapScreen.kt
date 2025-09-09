package com.example.andoridnewsapp.ui.scrap

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.search.ShoppingViewModel

@Composable
fun ScrapScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    shoppingSearchViewModel: ShoppingViewModel,
    modifier: Modifier = Modifier,
    onDeleteClick: (userId: String, productId: Int) -> Unit,
) {
    val currentUser by userViewModel.currentUser.collectAsState()
    val scrapQuery by shoppingSearchViewModel.scrapQuery.collectAsState()

    Scaffold(
        topBar = {
            TopBarNav(
                navController = navController,
                userViewModel = userViewModel,
                topBarTitle = "찜 목록"
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val focusManager = LocalFocusManager.current
            OutlinedTextField(
                value = scrapQuery,
                onValueChange = { shoppingSearchViewModel.searchWishlist(it) },
                label = { Text("찜 목록 검색") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "찜 목록 검색") },
                trailingIcon = {
                    if (scrapQuery.isNotEmpty()) {
                        IconButton(onClick = { shoppingSearchViewModel.searchWishlist("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            if (currentUser == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("로그인 후 이용해주세요.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                val lazyPagingItems = shoppingSearchViewModel.wishlistPagingFlow(currentUser!!.userId).collectAsLazyPagingItems()

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.link },
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            WishlistItem(
                                product = item,
                                onDeleteClick = { 
                                    onDeleteClick(currentUser!!.userId, item.productId)
                                    lazyPagingItems.refresh() // Refresh the list after deletion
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
                                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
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
                                        Text("찜 목록이 비어있습니다.", modifier = Modifier.align(Alignment.Center))
                                    }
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
fun WishlistItem(product: Product, onDeleteClick: () -> Unit) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = HtmlCompat.fromHtml(product.title, HtmlCompat.FROM_HTML_MODE_COMPACT).toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).clickable { 
                        product.link.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            context.startActivity(intent)
                        }
                     }
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Wishlist Item")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = product.image,
                contentDescription = product.title, 
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable { 
                        product.link.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            context.startActivity(intent)
                        }
                     },
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "최저가: ${product.lprice}원",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}