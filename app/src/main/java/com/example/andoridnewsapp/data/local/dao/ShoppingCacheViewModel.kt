package com.example.andoridnewsapp.data.local.dao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.andoridnewsapp.data.local.ShoppingDatabase
import com.example.andoridnewsapp.data.local.entry.ShoppingCache

class ShoppingCacheViewModel(application: Application) : AndroidViewModel(application) {
    private val _shoppingCaceDao = ShoppingDatabase.getInstance(application).shoppingCacheDao()

    suspend fun findByKeyword(keyword: String, timestamp: Long): ShoppingCache? {
        return _shoppingCaceDao.findByKeyword(keyword, timestamp)
    }

    suspend fun insert(cache: ShoppingCache) {
        _shoppingCaceDao.insert(cache)
    }
}