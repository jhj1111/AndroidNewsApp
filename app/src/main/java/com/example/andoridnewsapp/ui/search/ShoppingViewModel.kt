package com.example.andoridnewsapp.ui.search

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ShoppingDatabase.getInstance(application)
    private val productDao = database.productDao()
    private val wishlistDao = database.wishlistDao()
    private val shoppingCacheDao = database.shoppingCacheDao()
    private val searchHistoryDao = database.searchHistoryDao()

    private val shoppingRepository = ShoppingRepository(
        apiService = NaverRetrofit.api,
        shoppingCacheDao = shoppingCacheDao,
        productDao = productDao,
        searchHistoryDao = searchHistoryDao
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow("sim")
    val sortOption: StateFlow<String> = _sortOption.asStateFlow()

    val shoppingPagingFlow: Flow<PagingData<Product>> = combine(
        _searchQuery,
        _sortOption
    ) { query, sort ->
        Pair(query, sort)
    }.flatMapLatest { (query, sort) ->
        if (query.isNotBlank()) {
            shoppingRepository.getShoppingPagingStream(query, sort)
        } else {
//            Flow.empty()
            emptyFlow<PagingData<Product>>()
        }
    }.cachedIn(viewModelScope)

    fun searchArticles(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(sort: String) {
        _sortOption.value = sort
    }

    var articleList = mutableStateOf<SearchResult>(SearchResult(0,0,0, false, emptyList(), "", ""))

    fun fetchArticles(query: String, display: Int, start: Int, sort: String, default: String = "네이버", userId: String?) {
        viewModelScope.launch {
            try {
                val articleQuery =
                    articleQueryList(if (query == "") default else query, display, start, sort)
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
