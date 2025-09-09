package com.example.andoridnewsapp

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.ui.User.UserViewModel

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TopBarNav(
    navController: NavHostController,
    userViewModel: UserViewModel,
    topBarTitle: String,
) {
    val currentUser = userViewModel.currentUser.collectAsState()
    val currentUserNickname = currentUser.value?.nickname ?: "Guest"
    Log.d("TopBarNav", "currentUserNickname: $currentUserNickname")

    TopAppBar(
        title = { Text(topBarTitle) },
        actions = {
            Row {
                Text(currentUserNickname, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)

                IconButton(onClick = { navController.navigate(SEARCH_INPUT_SCREEN) }) {
                    Image(Icons.Filled.Search, contentDescription = "Search")
                }

                IconButton(onClick = {
                    if (currentUserNickname == "Guest") {
                        navController.navigate(LOGIN_SCREEN_ROOT)
                    } else {
                        userViewModel.logout()
                        navController.popBackStack()
                        navController.navigate(HOME)
                    }
                }
                ) {
                    Image(if (currentUserNickname=="Guest") Icons.Filled.Person else Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Login")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}
