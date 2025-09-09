package com.example.andoridnewsapp.ui.login

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.HOME
import com.example.andoridnewsapp.User_SignUp_ROOT
import com.example.andoridnewsapp.data.local.entry.User
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogInScreen(
    userViewModel: UserViewModel, // Added LogInViewModel parameter
    navController: NavHostController, // Removed default rememberNavController, as it's passed from NavHost
    modifier: Modifier = Modifier, // Keep the modifier parameter
) {
    val scope = rememberCoroutineScope()
    val userId = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(), // Apply the passed modifier
        topBar = { TopAppBar(title = { Text("로그인") }) }, // Changed title to "로그인"
        // Removed contentColor = Color.Yellow for a more standard appearance
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding) // Apply innerPadding from Scaffold
                .padding(16.dp) // Add overall padding for the content
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("로그인", style = MaterialTheme.typography.headlineSmall)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = userId.value,
                onValueChange = { newId -> userId.value = newId },
                label = { Text("아이디") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password.value,
                onValueChange = { newPassword -> password.value = newPassword },
                label = { Text("비밀번호") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(), // Hides password characters
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    scope.launch {
                        if (userViewModel.isValidUser(userId.value, password.value)) {
                            val currentUser: User? = userViewModel.getUserByUserId(userId.value)
                            Log.d("Login", "current User : ${currentUser}")

                            userViewModel.updateCurrentUser(currentUser)
                            navController.navigate(HOME) {
                                // Optional: Clear back stack up to home if login is successful
                                popUpTo(navController.graph.startDestinationId) {
                                    inclusive = true
                                }
                                launchSingleTop = true // Avoid multiple copies of home screen
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("로그인")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate(User_SignUp_ROOT)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("회원가입")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("돌아가기")
            }
        }
    }
}