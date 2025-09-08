package com.example.andoridnewsapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.andoridnewsapp.ARTICLE_SEARCH_ROUTE
import com.example.andoridnewsapp.HOME
import com.example.andoridnewsapp.LOGIN_SCREEN_ROOT
import com.example.andoridnewsapp.ui.home.HomeScreen
import com.example.andoridnewsapp.ui.login.LogInScreen
import com.example.andoridnewsapp.ui.search.ShoppingViewModel
import com.example.andoridnewsapp.ui.search.ShoppingSearchScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    articleViewModel: ShoppingViewModel,
) {
    NavHost(
        navController = navController,
        startDestination = HOME,
        modifier = modifier,
    ) {
        composable(route = HOME) {
            HomeScreen(
                articleViewModel = articleViewModel,
                onClick = {
                    navController.navigate(HOME)
                }
            )
        }

        composable(route = ARTICLE_SEARCH_ROUTE) {
            ShoppingSearchScreen(
                shoppingSearchViewModel = viewModel(),
            )
        }

        composable(route = LOGIN_SCREEN_ROOT) {
            LogInScreen(
                userViewModel = viewModel(),
                navController = navController,
            )
        }
    }
}
