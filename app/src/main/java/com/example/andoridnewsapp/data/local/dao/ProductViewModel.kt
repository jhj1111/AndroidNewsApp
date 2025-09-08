package com.example.andoridnewsapp.data.local.dao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.andoridnewsapp.data.local.ShoppingDatabase
import com.example.andoridnewsapp.data.local.entry.Product

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val productDao = ShoppingDatabase.getInstance(application).productDao()

    suspend fun insert(products: List<Product>) {
        productDao.insert(products)
    }

    suspend fun searchProducts(query: String): List<Product> {
        return productDao.searchProducts(query)
    }
}