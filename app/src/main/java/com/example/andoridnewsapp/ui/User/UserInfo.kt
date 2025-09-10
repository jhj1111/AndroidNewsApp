package com.example.andoridnewsapp.ui.User

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.HOME
import com.example.andoridnewsapp.User_SignUp_ROOT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInfo(
    navController: NavHostController,
    userViewModel: UserViewModel,
) {
    val currentUser by userViewModel.currentUser.collectAsState()

    Scaffold {
        innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            currentUser?.let {
                user ->
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "내 정보", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(32.dp))

                    InfoRow(label = "아이디", value = user.userId)
                    InfoRow(label = "닉네임", value = user.nickname)
                    InfoRow(label = "이메일", value = user.email)
                    InfoRow(label = "전화번호", value = user.phone)
                    InfoRow(label = "주소", value = user.address)

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = { navController.navigate(User_SignUp_ROOT) },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("내 정보 수정", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = {
                            userViewModel.logout()
                            navController.navigate(HOME) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }) {
                            Text("로그아웃")
                        }
                        Text("|", color = Color.Gray)
                        TextButton(onClick = {
                            userViewModel.deleteUser(user)
                            userViewModel.logout()
                            navController.navigate(HOME) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }) {
                            Text("회원탈퇴", color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.secondary)
    }
}