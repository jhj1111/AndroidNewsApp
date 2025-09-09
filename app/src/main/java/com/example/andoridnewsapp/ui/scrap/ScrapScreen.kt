package com.example.andoridnewsapp.ui.scrap

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import coil.compose.AsyncImage
import com.example.andoridnewsapp.TopBarNav
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.data.local.entry.Wishlist
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.search.ShoppingViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.produceState


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrapScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    shoppingSearchViewModel: ShoppingViewModel,
    modifier: Modifier = Modifier,
    onClick: (wishlist: Wishlist) -> Unit,
) {
    val currentUser by userViewModel.currentUser.collectAsState()
    val scope = rememberCoroutineScope()
    val allWishlist by produceState<List<Wishlist>>(initialValue = emptyList(), shoppingSearchViewModel) {
        shoppingSearchViewModel.getAllWishlist().collect { value = it }
    }

    var searchQuery by remember { mutableStateOf("") } // 초기 검색어
    var displayCount by remember { mutableStateOf(10) }
    var startPosition by remember { mutableStateOf(1) }
    var sortOrder by remember { mutableStateOf("sim") } // sim: 유사도, date: 날짜

    val userWishlist = remember(allWishlist, currentUser) {
        allWishlist.filter { it.userId == currentUser?.userId }
    }

    var searchedWishlist by remember { mutableStateOf<List<Wishlist>?>(null) }

    val displayList = searchedWishlist ?: userWishlist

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
        Column(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()) {
            SearchBarWithOptions(
                searchQuery = searchQuery,
                onQueryChange = {
                    searchQuery = it
                    if (it.isBlank()) {
                        searchedWishlist = null
                    }
                },
                displayCount = displayCount,
                onDisplayChange = { displayCount = it },
                startPosition = startPosition,
                onStartChange = { startPosition = it },
                sortOrder = sortOrder,
                onSortChange = { sortOrder = it },
                onSearch = {
                    scope.launch {
                        if (searchQuery.isBlank()) {
                            searchedWishlist = null
                        } else {
                            val results = mutableListOf<Wishlist>()
                            userWishlist.forEach { item ->
                                val product = shoppingSearchViewModel.getProductById(item.productId)
                                if (product?.title?.contains(searchQuery, ignoreCase = true) == true) {
                                    results.add(item)
                                }
                            }
                            searchedWishlist = results
                        }
                    }
                },
            )

            Box(modifier = Modifier.weight(1f)) {
                val emptyMessage = if (currentUser == null) "로그인 후 이용해주세요." else "찜 목록이 비어있습니다."
                if (displayList.isEmpty()) {
                    Text(
                        emptyMessage,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(
                            items = displayList,
                            key = { item -> item.wishlistId }, // 고유 키 사용
                        ) {
                            SearcedItem(shoppingViewModel = shoppingSearchViewModel, wishlist = it, currentUser = currentUser, onClick = onClick)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarWithOptions(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    displayCount: Int,
    onDisplayChange: (Int) -> Unit,
    startPosition: Int, // 이 파라미터는 현재 UI에서 직접 수정하지 않으므로, 필요 없다면 제거 가능
    onStartChange: (Int) -> Unit, // 이 파라미터는 현재 UI에서 직접 수정하지 않으므로, 필요 없다면 제거 가능
    sortOrder: String,
    onSortChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var showOptions by remember { mutableStateOf(false) }

    Column(
//        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                label = { Text("찜 목록 검색") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "찜 목록 검색") },
                trailingIcon = {
                    Row {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                            }
                        }
                        IconButton(onClick = { showOptions = !showOptions }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Search Options")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    onSearch()
                    focusManager.clearFocus()
                }),
                singleLine = true,
                maxLines = 1,
//                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                onSearch()
                focusManager.clearFocus()
            },
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Text("Search")
            }

        }

        AnimatedVisibility(visible = showOptions) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OptionDropdown(
                        label = "Display",
                        selectedValue = displayCount,
                        options = listOf(10, 20, 30, 50),
                        onSelected = onDisplayChange,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OptionDropdown(
                        label = "Sort by",
                        selectedValue = sortOrder,
                        options = listOf("sim", "date"), // sim: relevance, date: recency
                        optionLabels = mapOf("sim" to "Relevance", "date" to "Date"),
                        onSelected = onSortChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSearch()
                        focusManager.clearFocus()
                        showOptions = true // Optionally hide(false) options after search
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Apply & Search")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> OptionDropdown(
    label: String,
    selectedValue: T,
    options: List<T>,
    optionLabels: Map<T, String>? = null, // Optional map for display names
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val displayValue = optionLabels?.get(selectedValue) ?: selectedValue.toString()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor() // 필수: 메뉴를 올바르게 위치시키기 위함
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                val optionDisplayValue = optionLabels?.get(selectionOption) ?: selectionOption.toString()
                DropdownMenuItem(
                    text = { Text(optionDisplayValue) },
                    onClick = {
                        onSelected(selectionOption)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun SearcedItem(shoppingViewModel: ShoppingViewModel, wishlist: Wishlist, currentUser: User?, onClick: (wishlist: Wishlist) -> Unit) { // ItemsDto는 API 응답의 개별 기사 항목 DTO
    val context = LocalContext.current
    val product = remember { mutableStateOf<Product?>(null) }
    LaunchedEffect(wishlist) {
        product.value = shoppingViewModel.getProductById(wishlist.productId)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                product.value?.link.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, url?.toUri())
                    context.startActivity(intent)
                }
            },
        onClick = {
            onClick(wishlist)

        },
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
            val title = HtmlCompat.fromHtml(product.value?.title ?: "상품 없음", HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = product.value?.image,
                contentDescription = title, // 접근성을 위해 contentDescription 설정
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "최저가: ${product.value?.lprice}원",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
