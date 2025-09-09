package com.example.andoridnewsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.navigation.AppNavigation
import com.example.andoridnewsapp.ui.User.UserViewModel
import com.example.andoridnewsapp.ui.theme.AndoridNewsAppTheme

data class BottomNavigationItem(
    val label: String,
    val icon: ImageVector,
    val route: String = label
)

const val HOME = "home"
const val ARTICLE_SEARCH_ROUTE = "search"
const val ARTICLE_SCRAP_ROOT = "scrap"
const val USER_INFO_ROOT = "user_info"
const val LOGIN_SCREEN_ROOT = "login"
const val User_SignUp_ROOT = "signup"
const val SCRAP_ROOT = "scrap"
const val ADMIN_ROOT = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndoridNewsAppTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val bottomNavigationItems = listOf(
        BottomNavigationItem(
            label = HOME,
            icon = Icons.Filled.Home,
        ),
        BottomNavigationItem(
            label = ARTICLE_SEARCH_ROUTE,
            icon = Icons.Filled.Search,
        ),
        BottomNavigationItem(
            label = USER_INFO_ROOT,
            icon = Icons.Filled.Info,
        ),
        BottomNavigationItem(
            label = ARTICLE_SCRAP_ROOT,
            icon = Icons.Filled.Menu,
        )
    )

//    LaunchedEffect(Unit) {
//        TODO()
//    }

    AndoridNewsAppTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar {
                    bottomNavigationItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label)  },
                            label = { Text(text = item.label) },
                            selected = navController.currentDestination?.route == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }) {
            AppNavigation(
                navController = navController,
                modifier = Modifier.padding(it),
                userViewModel = viewModel(),
                shoppingViewModel = viewModel(),
            )
        }
    }
}