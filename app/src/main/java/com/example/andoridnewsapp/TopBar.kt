package com.example.andoridnewsapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.BackHand
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.ui.User.UserViewModel

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TopBarNav(
    navController: NavHostController,
    userViewModel: UserViewModel,
    topBarTitle: String,
) {
    val currentUser by userViewModel.currentUser.collectAsState()

    TopAppBar(
        title = {
            Text(
                text = topBarTitle.ifEmpty { "새싹 쇼핑몰" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        actions = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Text(currentUser?.nickname ?: "Guest")
                IconButton(onClick = { navController.navigate(SEARCH_INPUT_SCREEN) }) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search")
                }

                IconButton(onClick = { navController.navigate(SCRAP_ROOT) }) {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Scrap")
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (currentUser == null) {
                    TextButton(onClick = { navController.navigate(LOGIN_SCREEN_ROOT) }) {
                        Text("로그인", fontWeight = FontWeight.Bold)
                    }
                } else {
                    IconButton(onClick = { userViewModel.logout(); navController.navigate(HOME) }) {
                        Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = "User Info")
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
