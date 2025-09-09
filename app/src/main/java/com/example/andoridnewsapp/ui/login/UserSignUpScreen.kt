package com.example.andoridnewsapp.ui.login

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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
    userViewModel: UserViewModel,// 실제 사용 시 ViewModel 주입
    currentUserInfo: User? = null,
) {
    var currentUser = userViewModel.currentUser.collectAsState().value
    var isUpdate: Boolean? = null

    var userInfo = remember { mutableMapOf<String, MutableState<String>>() }
    var userId = remember { mutableStateOf("") }
    var password = remember { mutableStateOf("") }
    var nickname = remember { mutableStateOf("") }
    var email = remember { mutableStateOf("") }
    var phone = remember { mutableStateOf("") }
    var address = remember { mutableStateOf("") }
    userInfo.put("아이디", userId)
    userInfo.put("비밀번호", password)
    userInfo.put("닉네임", nickname)
    userInfo.put("이메일", email)
    userInfo.put("전화번호", phone)
    userInfo.put("주소", address)

    LaunchedEffect(Unit) {
        if (currentUserInfo != null && currentUser == currentUserInfo) {
            isUpdate = true

            userId.value = currentUser.userId
            nickname.value = currentUser.nickname
            email.value = currentUser.email
            phone.value = currentUser.phone
            address.value = currentUser.address
        } else {
            isUpdate = false

            userId.value = ""
            password.value = ""
            nickname.value = ""
            email.value = ""
            phone.value = ""
            address.value = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("회원가입") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            userInfo.forEach { (key, value) ->
                val infoText = if (key == "아이디" || key == "비밀번호") "로그인 정보" else "사용자 정보"
                item {
                    Text(infoText, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = value.value,
                        onValueChange = { value.value = it },
                        label = { Text(key) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
//            item { Spacer(modifier = Modifier.height(8.dp)) }
//
//            item {
//                Text("로그인 정보", style = MaterialTheme.typography.titleMedium)
//                OutlinedTextField(
//                    value = userId,
//                    onValueChange = { userId = it },
//                    label = { Text("아이디") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                OutlinedTextField(
//                    value = password,
//                    onValueChange = { password = it },
//                    label = { Text("비밀번호") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true,
//                    visualTransformation = PasswordVisualTransformation(),
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
//                )
//            }
//
//            item {
//                Text("사용자 정보", style = MaterialTheme.typography.titleMedium)
//                OutlinedTextField(
//                    value = nickname,
//                    onValueChange = { nickname = it },
//                    label = { Text("이름") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                OutlinedTextField(
//                    value = email,
//                    onValueChange = { email = it },
//                    label = { Text("이메일") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true,
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                OutlinedTextField(
//                    value = phone,
//                    onValueChange = { phone = it },
//                    label = { Text("전화번호") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true,
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                OutlinedTextField(
//                    value = address,
//                    onValueChange = { address = it },
//                    label = { Text("주소") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )
//            }

            item {
                val scope = rememberCoroutineScope()
                Log.d("UserSignUpScreen", "userId: ${currentUser?.userId}")
                Button(
                    onClick = {
                        val user = if (isUpdate==false) {
                            val passwordHash = getHash(password.value)
                            val user = User(
                                userId = userId.value,
                                passwordHash = passwordHash,
                                nickname = nickname.value,
                                profileImageUrl = "",
                                email = email.value,
                                phone = phone.value,
                                address = address.value,
                                isActive = true,
                                updatedAt = Date(),
                            )
                            scope.launch {
                                userViewModel.signUp(user)
                            }
                            user
                        } else {
                            val passwordHash = getHash(password.value)
                            val user = currentUser?.copy(
                                userId = userId.value,
                                passwordHash = passwordHash,
                                nickname = nickname.value,
                                profileImageUrl = "",
                                email = email.value,
                                phone = phone.value,
                                address = address.value,
                                isActive = true,
                                updatedAt = Date(),
                            ) ?: User(
                                userId = userId.value,
                                passwordHash = passwordHash,
                                nickname = nickname.value,
                                profileImageUrl = "",
                                email = email.value,
                                phone = phone.value,
                                address = address.value,
                                isActive = true,
                                updatedAt = Date(),
                            )
                            scope.launch {
                                userViewModel.updateUser(user)
                            }
                            user
                        }

                        userViewModel.updateCurrentUser(user)
                        navController.navigate(HOME)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
//                    enabled = userId.isNotBlank() && password.isNotBlank() && nickname.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && address.isNotBlank()
                    enabled = userInfo.values.all { it.value.isNotBlank() }
                ) {
                    Text("가입하기")
                }
            }
        }
    }
}
