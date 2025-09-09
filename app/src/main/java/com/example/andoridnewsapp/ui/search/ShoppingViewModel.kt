package com.example.andoridnewsapp.ui.search

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Transaction
import com.example.andoridnewsapp.data.local.ShoppingDatabase
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.SearchHistory
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.data.local.entry.Wishlist
import com.example.andoridnewsapp.data.remote.NaverRetrofit
import com.example.andoridnewsapp.data.repository.SearchResult
import com.example.andoridnewsapp.data.repository.ShoppingRepository
import com.example.andoridnewsapp.data.repository.articleQueryList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    // 1. 데이터베이스 인스턴스 및 DAO 가져오기
    private val database = ShoppingDatabase.getInstance(application)
    private val productDao = database.productDao()
    private val wishlistDao = database.wishlistDao()
    private val shoppingCacheDao = database.shoppingCacheDao()
    private val searchHistoryDao = database.searchHistoryDao()

    // 2. Repository에 필요한 의존성(API, DAO)을 전달하여 초기화
    private val shoppingRepository = ShoppingRepository(
        apiService = NaverRetrofit.api,
        shoppingCacheDao = shoppingCacheDao,
        productDao = productDao,
        searchHistoryDao = searchHistoryDao
    )

    var articleList = mutableStateOf<SearchResult>(SearchResult(0, 0, 0, false, emptyList(), "", ""))
        private set

    private val _sortOption = MutableStateFlow("sim")
    val sortOption: StateFlow<String> = _sortOption.asStateFlow()

    private var currentQuery = ""
    private var currentStart = 1
    private val display = 20
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLastPage = MutableStateFlow(false)
    val isLastPage: StateFlow<Boolean> = _isLastPage.asStateFlow()

    fun setSortOption(sort: String) {
        _sortOption.value = sort
        searchArticles(currentQuery, userId = null)
    }

    fun searchArticles(query: String, userId: String?) {
        currentQuery = query
        currentStart = 1
        _isLastPage.value = false
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val articleQuery = articleQueryList(if(query=="") "네이버" else query, display, currentStart, _sortOption.value)
                val result = shoppingRepository.getArticles(articleQuery)
                articleList.value = result
                if (result.products.size < display) {
                    _isLastPage.value = true
                }
                if (userId != null && query.isNotBlank()) {
                    shoppingRepository.saveSearchToHistory(userId, articleQuery, result)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNextPage(userId: String?) {
        if (_isLoading.value || _isLastPage.value) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                currentStart += display
                val articleQuery = articleQueryList(currentQuery, display, currentStart, _sortOption.value)
                val result = shoppingRepository.getArticles(articleQuery)

                if (result.products.isEmpty()) {
                    _isLastPage.value = true
                } else {
                    val currentProducts = articleList.value.products
                    val newProducts = currentProducts + result.products
                    articleList.value = articleList.value.copy(products = newProducts)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun fetchArticles(query: String, display: Int, start: Int, sort: String, default: String = "네이버", userId: String?) {
        viewModelScope.launch {
            try {
                val articleQuery = articleQueryList(if(query=="") default else query, display, start, sort)
                // 3. 초기화된 repository의 함수 사용
                val result = shoppingRepository.getArticles(articleQuery)
                articleList.value = result

                // 검색 기록 저장
                if (userId != null && query.isNotBlank()) {
                    shoppingRepository.saveSearchToHistory(userId, articleQuery, result)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getRecentSearches(userId: String): Flow<List<SearchHistory>> {
        return shoppingRepository.getRecentSearches(userId)
    }

    fun deleteSearchHistory(searchHistory: SearchHistory) {
        viewModelScope.launch {
            shoppingRepository.deleteSearchHistory(searchHistory)
        }
    }

    fun clearAllSearchHistory(userId: String) {
        viewModelScope.launch {
            shoppingRepository.clearAllSearchHistory(userId)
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