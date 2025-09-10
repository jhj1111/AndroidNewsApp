package com.example.andoridnewsapp.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.*
import androidx.room.Transaction
import com.example.andoridnewsapp.data.local.ShoppingDatabase
import com.example.andoridnewsapp.data.local.entry.*
import com.example.andoridnewsapp.data.remote.NaverRetrofit
import com.example.andoridnewsapp.utils.ReorderingPagingSource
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

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalPagingApi::class)
class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ShoppingDatabase.getInstance(application)
    private val productDao = database.productDao()
    private val wishlistDao = database.wishlistDao()
    private val shoppingCacheDao = database.shoppingCacheDao()
    private val searchHistoryDao = database.searchHistoryDao()
    private val searchClickHistoryDao = database.searchClickHistoryDao()
    private val userInteractionDao = database.userInteractionDao()

    private val shoppingRepository = ShoppingRepository(
        apiService = NaverRetrofit.api,
        shoppingCacheDao = shoppingCacheDao,
        productDao = productDao,
        searchHistoryDao = searchHistoryDao,
        wishlistDao = wishlistDao,
        searchClickHistoryDao = searchClickHistoryDao,
        userInteractionDao = userInteractionDao
    )

    // For Recommended Products
    private val _recommendedProducts = MutableStateFlow<List<Product>>(emptyList())
    val recommendedProducts: StateFlow<List<Product>> = _recommendedProducts.asStateFlow()

    // For Related Products
    private val _relatedProducts = MutableStateFlow<List<Product>>(emptyList())
    val relatedProducts: StateFlow<List<Product>> = _relatedProducts.asStateFlow()

    private val _wishlistProducts = MutableStateFlow<List<Product>>(emptyList())
    val wishlistProducts: StateFlow<List<Product>> = _wishlistProducts.asStateFlow()

    private val _generalRecommendedProducts = MutableStateFlow<List<Product>>(emptyList())
    val generalRecommendedProducts: StateFlow<List<Product>> = _generalRecommendedProducts.asStateFlow()

    // For API Search Screen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _sortOption = MutableStateFlow("sim")
    val sortOption: StateFlow<String> = _sortOption.asStateFlow()
    private val _userId = MutableStateFlow<String?>(null)

    val shoppingPagingFlow: Flow<PagingData<Product>> = combine(
        _searchQuery,
        _sortOption,
        _userId
    ) { query, sort, userId ->
        Triple(query, sort, userId)
    }.flatMapLatest { (query, sort, userId) ->
        if (query.isNotBlank()) {
            if (userId == null) {
                shoppingRepository.getShoppingPagingStream(query, sort)
            } else {
                val preferences = shoppingRepository.getTopUserPreferences(userId)
                val interactions = shoppingRepository.getUserInteractions(userId)
                if (preferences.isEmpty()) {
                    shoppingRepository.getShoppingPagingStream(query, sort)
                } else {
                    Pager(
                        config = PagingConfig(pageSize = 20, enablePlaceholders = false),
                        pagingSourceFactory = {
                            ReorderingPagingSource(
                                shoppingApi = NaverRetrofit.api,
                                query = query,
                                sort = sort,
                                preferences = preferences,
                                userInteractions = interactions,
                                userId = userId
                            )
                        }
                    ).flow
                }
            }
        } else {
            emptyFlow()
        }
    }.cachedIn(viewModelScope)

    fun fetchRecommendedProducts(userId: String) {
        viewModelScope.launch {
            val preferences = shoppingRepository.getTopUserPreferences(userId)
            if (preferences.isNotEmpty()) {
                val brands = preferences.mapNotNull { it.brand }
                val categories = preferences.mapNotNull { it.category1 }
                _recommendedProducts.value = shoppingRepository.getRecommendedProducts(brands, categories)
            }
        }
    }

    fun fetchRelatedProducts(query: String) {
        viewModelScope.launch {
            _relatedProducts.value = shoppingRepository.getMostClickedProductsForQuery(query)
        }
    }

    fun fetchGeneralRecommendations() {
        viewModelScope.launch {
            _generalRecommendedProducts.value = shoppingRepository.getNewArrivals(10)
        }
    }

    fun fetchWishlist(userId: String) {
        viewModelScope.launch {
            _wishlistProducts.value = shoppingRepository.getWishlistProducts(userId, 10)
        }
    }

    suspend fun searchArticles(query: String, userId: String?): Long? {
        _searchQuery.value = query
        _userId.value = userId
        fetchRelatedProducts(query)
        if (!userId.isNullOrBlank() && query.isNotBlank()) {
            val searchHistory = SearchHistory(
                userId = userId,
                searchKeyword = query,
                searchedAt = Date(),
                resultCount = 0, // Paging3 doesn't provide total count upfront
                searchFilters = null,
                categoryFilter = null
            )
            return shoppingRepository.insertSearchHistory(searchHistory)
        }
        return null
    }

    fun recordSearchClick(searchId: Int, productId: Int, userId: String) {
        viewModelScope.launch {
            val searchClickHistory = SearchClickHistory(
                searchId = searchId,
                productId = productId,
                clickedAt = Date()
            )
            shoppingRepository.insertSearchClickHistory(searchClickHistory)

            val interaction = UserInteraction(
                userId = userId,
                productId = productId,
                interactionType = "CLICK",
                interactionWeight = 2,
                interactionTime = Date()
            )
            userInteractionDao.insert(interaction)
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
    suspend fun insert(product: Product, currentUser: User): Long {
        val productId = productDao.insert(product)
        val wishlist = Wishlist(
            userId = currentUser.userId,
            productId = productId.toInt(),
            memo = null,
            isActive = true,
            priorityLevel = 3
        )
        wishlistDao.insert(wishlist)

        // Record purchase interaction
        val interaction = UserInteraction(
            userId = currentUser.userId,
            productId = productId.toInt(),
            interactionType = "PURCHASE",
            interactionWeight = 5,
            interactionTime = Date()
        )
        userInteractionDao.insert(interaction)

        return productId
    }

    fun delete(wishlist: Wishlist) {
        viewModelScope.launch {
            wishlistDao.delete(wishlist)
        }
    }
}