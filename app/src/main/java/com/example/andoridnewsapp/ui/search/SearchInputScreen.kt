package com.example.andoridnewsapp.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.SHOPPING_SEARCH_RESULT_SCREEN
import com.example.andoridnewsapp.data.local.entry.SearchHistory
import com.example.andoridnewsapp.ui.User.UserViewModel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun SearchInputScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    shoppingViewModel: ShoppingViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    val currentUser by userViewModel.currentUser.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val recentSearches by remember(currentUser) {
        currentUser?.let { shoppingViewModel.getRecentSearches(it.userId) } ?: emptyFlow()
    }.collectAsState(initial = emptyList())

    val relatedSearches = recentSearches.filter { it.searchKeyword.contains(searchQuery) }

    fun performSearch() {
        if (searchQuery.isNotBlank()) {
            val encodedQuery = URLEncoder.encode(searchQuery, StandardCharsets.UTF_8.name())
            navController.navigate("$SHOPPING_SEARCH_RESULT_SCREEN/$encodedQuery")
        }
    }

    Scaffold {
        paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("검색어를 입력하세요") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""

                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        performSearch()
                        focusManager.clearFocus()
                    }),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                )
            }

            if (recentSearches.isNotEmpty() && searchQuery.isEmpty()) {
                LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("최근 검색어", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { currentUser?.let { shoppingViewModel.clearAllSearchHistory(it.userId) } }) {
                                Text("전체 삭제")
                            }
                        }
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )
                    }
                    items(recentSearches) { history ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    searchQuery = history.searchKeyword
                                    performSearch()
                                 }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = "History Icon")
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(history.searchKeyword, modifier = Modifier.weight(1f))
                            IconButton(onClick = { shoppingViewModel.deleteSearchHistory(history) }) {
                                Icon(Icons.Default.Clear, contentDescription = "Delete History")
                            }
                        }
                    }
                }
            } else if (recentSearches.isNotEmpty() && searchQuery.isNotEmpty()) {
                LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("연관 검색어", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { currentUser?.let { shoppingViewModel.clearAllSearchHistory(it.userId) } }) {
                                Text("전체 삭제")
                            }
                        }
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )
                    }
                    items(relatedSearches) { history ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    searchQuery = history.searchKeyword
                                    performSearch()
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = "History Icon")
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(history.searchKeyword, modifier = Modifier.weight(1f))
                            IconButton(onClick = { shoppingViewModel.deleteSearchHistory(history) }) {
                                Icon(Icons.Default.Clear, contentDescription = "Delete History")
                            }
                        }
                    }

                }

            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}