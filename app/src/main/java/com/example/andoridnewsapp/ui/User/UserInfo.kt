package com.example.andoridnewsapp.ui.User

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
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
    val currentUser = userViewModel.currentUser.collectAsState().value
    var userInfo = remember { mutableMapOf<String, MutableState<String>>() }

    userInfo.put("아이디", remember { mutableStateOf(currentUser?.userId ?: "") })
    userInfo.put("비밀번호", remember { mutableStateOf("") })
    userInfo.put("닉네임", remember { mutableStateOf(currentUser?.nickname ?: "") })
    userInfo.put("이메일", remember { mutableStateOf(currentUser?.email ?: "") })
    userInfo.put("전화번호", remember { mutableStateOf(currentUser?.phone ?: "") })
    userInfo.put("주소", remember { mutableStateOf(currentUser?.address ?: "") })
    userInfo.put("생성일자", remember { mutableStateOf(currentUser?.createdAt?.toString() ?: "") })
    userInfo.put("수정일자", remember { mutableStateOf(currentUser?.updatedAt?.toString() ?: "") })

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("회원 정보") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            userInfo.forEach { (key, value) ->
                if (key == "아이디") Text("로그인 정보")
                Text("${key} : ${value.value}")
                if (key == "비밀번호") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("사용자 정보")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row() {
                Button(onClick = {
                    userViewModel.logout()
                    navController.navigate(HOME)
                }
                ) {
                    Text("로그아웃")
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = {
                    navController.navigate(User_SignUp_ROOT)
                }
                ) {
                    Text("회원 정보 수정")
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = {
                    userViewModel.deleteUser(currentUser!!)
                    userViewModel.logout()
                    navController.navigate(HOME)
                }
                ) {
                    Text("회원 탈퇴")
                }
            }
        }
    }
}