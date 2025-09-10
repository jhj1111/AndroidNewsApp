package com.example.andoridnewsapp.ui.User

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.andoridnewsapp.HOME
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.utils.getHash
import kotlinx.coroutines.launch
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSignUpScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
) {
    val currentUser by userViewModel.currentUser.collectAsState()
    val isUpdate = currentUser != null

    val userId = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val nickname = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val address = remember { mutableStateOf("") }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            userId.value = it.userId
            nickname.value = it.nickname
            email.value = it.email
            phone.value = it.phone
            address.value = it.address
        }
    }

    Scaffold {
        innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isUpdate) "내 정보 수정" else "회원가입",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 로그인 정보
            Text("로그인 정보", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = userId.value,
                onValueChange = { userId.value = it },
                label = { Text("아이디") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isUpdate // 아이디는 수정 불가
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password.value,
                onValueChange = { password.value = it },
                label = { Text("비밀번호") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 사용자 정보
            Text("사용자 정보", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = nickname.value,
                onValueChange = { nickname.value = it },
                label = { Text("닉네임") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email.value,
                onValueChange = { email.value = it },
                label = { Text("이메일") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = phone.value,
                onValueChange = { phone.value = it },
                label = { Text("전화번호") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = address.value,
                onValueChange = { address.value = it },
                label = { Text("주소") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            val scope = rememberCoroutineScope()
            Button(
                onClick = {
                    val userToSave = if (!isUpdate) {
                        User(
                            userId = userId.value,
                            passwordHash = getHash(password.value),
                            nickname = nickname.value,
                            profileImageUrl = "",
                            email = email.value,
                            phone = phone.value,
                            address = address.value,
                            isActive = true,
                            updatedAt = Date(),
                        )
                    } else {
                        currentUser!!.copy(
                            passwordHash = if(password.value.isNotEmpty()) getHash(password.value) else currentUser!!.passwordHash,
                            nickname = nickname.value,
                            email = email.value,
                            phone = phone.value,
                            address = address.value,
                            updatedAt = Date(),
                        )
                    }

                    scope.launch {
                        if (isUpdate) {
                            userViewModel.updateUser(userToSave)
                        } else {
                            userViewModel.signUp(userToSave)
                        }
                        userViewModel.updateCurrentUser(userToSave)
                        navController.navigate(HOME) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(vertical = 8.dp),
                enabled = userId.value.isNotBlank() && password.value.isNotBlank() && nickname.value.isNotBlank() && email.value.isNotBlank()
            ) {
                Text(
                    text = if (isUpdate) "수정하기" else "가입하기",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
