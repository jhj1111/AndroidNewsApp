package com.example.andoridnewsapp.ui.search

import android.app.Application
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
import com.example.andoridnewsapp.data.repository.ShoppingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.util.Date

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
        searchHistoryDao = searchHistoryDao,
        wishlistDao = wishlistDao
    )

    // For API Search Screen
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
            emptyFlow()
        }
    }.cachedIn(viewModelScope)

    fun searchArticles(query: String, userId: String?) {
        _searchQuery.value = query
        if (!userId.isNullOrBlank() && query.isNotBlank()) {
            viewModelScope.launch {
                val searchHistory = SearchHistory(
                    userId = userId,
                    searchKeyword = query,
                    searchedAt = Date(),
                    resultCount = 0, // Paging3 doesn't provide total count upfront
                    searchFilters = null,
                    categoryFilter = null
                )
                shoppingRepository.insertSearchHistory(searchHistory)
            }
        }
    }

    fun setSortOption(sort: String) {
        _sortOption.value = sort
    }

    // For Scrap Screen
    private val _scrapQuery = MutableStateFlow("")
    val scrapQuery: StateFlow<String> = _scrapQuery.asStateFlow()

    fun wishlistPagingFlow(userId: String): Flow<PagingData<Product>> = _scrapQuery.flatMapLatest { query ->
        shoppingRepository.getWishlistPagingStream(userId, query)
    }.cachedIn(viewModelScope)

    fun searchWishlist(query: String) {
        _scrapQuery.value = query
    }

    fun deleteWishlistItem(userId: String, productId: Int) {
        viewModelScope.launch {
            val wishlistItem = shoppingRepository.getWishlistByProductId(userId, productId)
            wishlistItem?.let { wishlistDao.delete(it) }
        }
    }

    // Common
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

    fun delete(wishlist: Wishlist) {
        viewModelScope.launch {
            wishlistDao.delete(wishlist)
        }
    }
}