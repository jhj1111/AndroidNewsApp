package com.example.andoridnewsapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.andoridnewsapp.* 
import com.example.andoridnewsapp.ui.camera.CameraScreen
import com.example.andoridnewsapp.ui.home.HomeScreen
import com.example.andoridnewsapp.ui.User.LogInScreen
import com.example.andoridnewsapp.ui.User.UserInfo
import com.example.andoridnewsapp.ui.User.UserSignUpScreen
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.scrap.ScrapScreen
import com.example.andoridnewsapp.ui.search.SearchInputScreen
import com.example.andoridnewsapp.ui.search.ShoppingViewModel
import com.example.andoridnewsapp.ui.search.ShoppingSearchScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    userViewModel: UserViewModel,
    shoppingViewModel: ShoppingViewModel,
) {
    NavHost(
        navController = navController,
        startDestination = HOME,
        modifier = modifier,
    ) {
        composable(route = HOME) {
            HomeScreen(
                navController = navController,
                userViewModel = userViewModel,
                shoppingViewModel = viewModel(),
                onClick = {
                    navController.navigate(HOME)
                }
            )
        }

        composable(route = "$SHOPPING_SEARCH_RESULT_SCREEN/{query}", arguments = listOf(navArgument("query") { type = NavType.StringType })) {
            backStackEntry ->
            val query = backStackEntry.arguments?.getString("query") ?: ""
            ShoppingSearchScreen(
                navController = navController,
                userViewModel = userViewModel,
                shoppingSearchViewModel = shoppingViewModel,
                query = query,
//                onClick = { product, currentUser ->
//                    if (currentUser != null) shoppingViewModel.insert(product, currentUser)
//                }
            )
        }

        composable(route = SEARCH_INPUT_SCREEN) {
            SearchInputScreen(
                navController = navController,
                userViewModel = userViewModel,
                shoppingViewModel = shoppingViewModel
            )
        }

        composable(route = SCRAP_ROOT) {
            ScrapScreen(
                navController = navController,
                userViewModel = userViewModel,
                shoppingSearchViewModel = shoppingViewModel,
                onDeleteClick = { userId, productId ->
                    shoppingViewModel.deleteWishlistItem(userId, productId)
                }
            )
        }

        composable(route = CAMERA_ROOT) {
            CameraScreen()
        }

        composable(route = LOGIN_SCREEN_ROOT) {
            LogInScreen(
                userViewModel = userViewModel,
                navController = navController,
            )
        }

        composable(route = User_SignUp_ROOT) {
            UserSignUpScreen(
                navController = navController,
                userViewModel = userViewModel,
            )
        }

        composable(route = USER_INFO_ROOT) {
            UserInfo(
                navController = navController,
                userViewModel = userViewModel,
            )
        }
    }
}
