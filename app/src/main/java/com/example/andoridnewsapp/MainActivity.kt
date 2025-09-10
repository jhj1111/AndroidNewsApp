package com.example.andoridnewsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.andoridnewsapp.navigation.AppNavigation
import com.example.andoridnewsapp.ui.theme.AndoridNewsAppTheme

data class BottomNavigationItem(
    val label: String,
    val icon: ImageVector,
    val route: String = label
)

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
            label = "카메라",
            icon = Icons.Filled.CameraAlt,
            route = CAMERA_ROOT
        ),
        BottomNavigationItem(
            label = "찜목록",
            icon = Icons.Filled.AddShoppingCart,
            route = ARTICLE_SCRAP_ROOT
        ),
        BottomNavigationItem(
            label = "회원정보",
            icon = Icons.Filled.Person,
            route = USER_INFO_ROOT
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
                                navController.navigate(item.route)
                            }
                        )
                    }
                }
            }) { innerPadding ->
            AppNavigation(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
                userViewModel = viewModel(),
                shoppingViewModel = viewModel(),
            )
        }
    }
}