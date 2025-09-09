package com.example.andoridnewsapp.ui.search

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Transaction
import com.example.andoridnewsapp.data.local.ShoppingDatabase
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.data.local.entry.Wishlist
import com.example.andoridnewsapp.data.remote.NaverRetrofit
import com.example.andoridnewsapp.data.repository.SearchResult
import com.example.andoridnewsapp.data.repository.ShoppingRepository
import com.example.andoridnewsapp.data.repository.articleQueryList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    // 1. 데이터베이스 인스턴스 및 DAO 가져오기
    private val database = ShoppingDatabase.getInstance(application)
    private val productDao = database.productDao()
    private val wishlistDao = database.wishlistDao()
    private val shoppingCacheDao = database.shoppingCacheDao() // ShoppingDatabase에 shoppingCacheDao()가 정의되어 있어야 합니다.
    // 2. Repository에 필요한 의존성(API, DAO)을 전달하여 초기화
    private val shoppingRepository = ShoppingRepository(
        apiService = NaverRetrofit.api,
        shoppingCacheDao = shoppingCacheDao,
        productDao = productDao
    )

    var articleList = mutableStateOf<SearchResult>(SearchResult(0, 0, 0, false, emptyList(), "", ""))
        private set

    fun fetchArticles(query: String, display: Int, start: Int, sort: String, default: String = "네이버") {
        viewModelScope.launch {
            try {
                val articleQueryList = articleQueryList(if(query=="") default else query, display, start, sort)
                // 3. 초기화된 repository의 함수 사용
                articleList.value = shoppingRepository.getArticles(articleQueryList)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getAllWishlist(): StateFlow<List<Wishlist>> {
        val wishlistAll = wishlistDao.getAllWishlists()
        return MutableStateFlow(wishlistAll)
    }

    suspend fun getProductById(productId: Int): Product? {
        return productDao.getProductById(productId)
    }
    // INSERT
    fun insert(product: Product) {
        viewModelScope.launch {
            productDao.insert(product)
        }
    }

    fun insert(products: List<Product>) {
        viewModelScope.launch {
            productDao.insert(products)
        }
    }

    fun insert(wishlist: Wishlist) {
        viewModelScope.launch {
            wishlistDao.insert(wishlist)
        }
    }

    @Transaction
    fun insert(product: Product, currentUser: User) {
        viewModelScope.launch {
            val productId = productDao.insert(product)
            val wishlist = Wishlist(
                userId = currentUser.userId,
                productId = productId.toInt(),
                memo = null,
                isActive = true,
                priorityLevel = 3
            )
            wishlistDao.insert(wishlist)
        }
    }
    // DELETE
    fun delete(product: Product) {
        viewModelScope.launch {
            productDao.delete(product)
        }
    }

    fun delete(wishlist: Wishlist) {
        viewModelScope.launch {
            wishlistDao.delete(wishlist)
        }
    }
}
