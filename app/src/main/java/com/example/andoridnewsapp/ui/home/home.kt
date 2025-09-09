package com.example.andoridnewsapp.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.TopBarNav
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
    val currentUser = remember { mutableStateOf<User?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(currentUser) {
        scope.launch {
            currentUser.value = userViewModel.currentUser.value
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
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text(text = "Home")
        }
    }
}