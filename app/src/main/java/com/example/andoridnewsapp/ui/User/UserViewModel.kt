package com.example.andoridnewsapp.ui.User

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.andoridnewsapp.data.local.ShoppingDatabase
//import com.example.andoridnewsapp.data.local.UserDatabase
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.utils.getHash
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(application: Application): AndroidViewModel(application) {
    private val _userDao = ShoppingDatabase.getInstance(application).userDao()
    private val _listUsers = MutableStateFlow<List<User>>(emptyList<User>())
    private val _currentUser = MutableStateFlow<User?>(null)

    val listUsers: StateFlow<List<User>> get() = _listUsers.asStateFlow()
    val currentUser: StateFlow<User?> get() = _currentUser.asStateFlow()

    fun fetchAllUsers() {
        viewModelScope.launch {
            _userDao.getAllUsers().collect { list ->
                _listUsers.value = list
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _currentUser.value = null
        }
    }
    // is function
    fun isValidUserId(userId: String): Boolean {
        if (_listUsers.value == emptyList<User>()) fetchAllUsers()
        return listUsers.value.none { it.userId == userId }
    }

    fun isValidNickName(nickname: String): Boolean {
        if (_listUsers.value == emptyList<User>()) fetchAllUsers()
        return listUsers.value.none { it.nickname == nickname }
    }

    fun isValidUser(userId: String, password: String): Boolean {
        if (_listUsers.value == emptyList<User>()) fetchAllUsers()
        val passwordHash = getHash(password)
        return listUsers.value.any { it.userId == userId && it.passwordHash == passwordHash }
    }
    // SELCET funtion
    suspend fun getUserByUserId(userId: String): User? {
        return _userDao.getUserByUserId(userId)
    }
    // INSERT function
    fun signUp(user: User) {
        viewModelScope.launch {
            _userDao.insert(user)
        }
    }
    // UPDATE function
    fun updateUser(user: User) {
        viewModelScope.launch {
            _userDao.update(user)
        }
    }

    fun updateCurrentUser(currentUser: User?) {
        viewModelScope.launch {
            _currentUser.value = currentUser
        }
    }
    // Delete funtion
    fun deleteUser(user: User) {
        viewModelScope.launch {
            _userDao.delete(user)
        }
    }
}