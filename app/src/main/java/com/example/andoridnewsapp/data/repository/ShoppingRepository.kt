package com.example.andoridnewsapp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.andoridnewsapp.BuildConfig
import com.example.andoridnewsapp.data.local.dao.*
import com.example.andoridnewsapp.data.local.entry.*
import com.example.andoridnewsapp.data.remote.NaverRetrofit
import com.example.andoridnewsapp.utils.ShoppingPagingSource
import com.example.andoridnewsapp.data.remote.api.ShoppingApi
import com.example.andoridnewsapp.utils.parseApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import java.util.Date

data class articleQueryList(
    val query: String,
    val display: Int = 10,
    val start: Int = 1,
    val sort: String = "sim",   // sim: 유사도순, date: 날짜순
    val filter: String? = null,
    val exclude: String? = null,
    val page: Int = 1,
    val pageSize: Int = 10,
)

class ShoppingRepository(
    private val apiService: ShoppingApi,
    private val shoppingCacheDao: ShoppingCacheDao,
    private val productDao: ProductDao,
    private val searchHistoryDao: SearchHistoryDao,
    private val wishlistDao: WishlistDao,
    private val searchClickHistoryDao: SearchClickHistoryDao,
    private val userInteractionDao: UserInteractionDao
) {
    companion object {
        private const val CACHE_EXPIRATION_MINUTES = 5 * 60 * 1000L    // 5분
        private const val NETWORK_PAGE_SIZE = 20
    }

    fun getShoppingPagingStream(query: String, sort: String): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(
                pageSize = NETWORK_PAGE_SIZE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ShoppingPagingSource(apiService, query, sort) }
        ).flow
    }

    fun getWishlistPagingStream(userId: String, query: String): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(
                pageSize = NETWORK_PAGE_SIZE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { productDao.getWishlistPagingSource(userId, query) }
        ).flow
    }

    suspend fun getUserInteractions(userId: String): List<UserInteraction> {
        return userInteractionDao.getUserInteractions(userId)
    }

    suspend fun getWishlistByProductId(userId: String, productId: Int): Wishlist? {
        return wishlistDao.getWishlistByProductId(userId, productId)
    }

    suspend fun insertSearchClickHistory(searchClickHistory: SearchClickHistory) {
        searchClickHistoryDao.insert(searchClickHistory)
    }

    suspend fun getTopUserPreferences(userId: String): List<UserPreference> {
        val inferred = searchClickHistoryDao.getInferredPreferences(userId)
        val now = Date()
        return inferred.map {
            UserPreference(
                category1 = it.category1,
                category2 = it.category2,
                category3 = it.category3,
                category4 = it.category4,
                brand = it.brand,
                maker = it.maker,
                minPrice = null, // Not inferred from clicks
                maxPrice = null, // Not inferred from clicks
                interactionCount = it.interactionCount,
                createdAt = now,
                updatedAt = now
            )
        }
    }

    suspend fun getRecommendedProducts(brands: List<String>, categories: List<String>): List<Product> {
        return productDao.getRecommendedProducts(brands, categories)
    }

    suspend fun getMostClickedProductsForQuery(query: String): List<Product> {
        return productDao.getMostClickedProductsForQuery(query)
    }

    suspend fun getNewArrivals(limit: Int): List<Product> {
        return productDao.getNewArrivals(limit)
    }

    suspend fun getWishlistProducts(userId: String, limit: Int): List<Product> {
        return productDao.getWishlistProducts(userId, limit)
    }

    suspend fun getArticles(queryList: articleQueryList): SearchResult {
        // 만료된 캐시 삭제
        shoppingCacheDao.deleteExpiredCashes(System.currentTimeMillis())

        val cacheKey = generateCacheKey(queryList)
        // 캐시가 있는지 확인
        val cache = shoppingCacheDao.findByKeyword(cacheKey, System.currentTimeMillis())
        // 캐시 존재 시 저장된 캐시 결과 반환
        if (cache != null && cache.isValid && cache.searchKeyword.split("_")[2].toInt() >= queryList.display) {
            println("파서 결과 : ${parseApiResponse(cache.apiResponse)}")
            return parseApiResponse(cache.apiResponse)
        }

        // 캐시가 없거나 만료된 경우 API 호출
        val response = NaverRetrofit.api.getArticles(
            clientId = BuildConfig.NAVER_CLIENT_ID, // BuildConfig 사용
            clientSecret = BuildConfig.NAVER_CLIENT_SECRET, // BuildConfig 사용
            query = queryList.query,
            display = queryList.display,
            start = (queryList.page - 1) * queryList.pageSize + 1,
            sort = queryList.sort,
            filter = queryList.filter,
            exclude = queryList.exclude,
        )
        // api 결과를 캐시에 저장
        val cacheEntity = ShoppingCache(
            searchKeyword = cacheKey,
            apiResponse = Gson().toJson(response),
            cachedAt = Date(),
            expiresAt = Date((System.currentTimeMillis() + CACHE_EXPIRATION_MINUTES)),
            isValid = true
        )
        shoppingCacheDao.insert(cacheEntity)

        return SearchResult(
            totalCount = response.total,
            currentPage = queryList.page,
            pageSize = queryList.pageSize,
            hasNext = (response.start + response.display - 1) < response.total,
            // 상품 목록
            products = response.items.map { it.toEntity() },
            // 검색 제목 (JSON 응답에는 별도의 제목이 없으므로, 필요 시 UI에서 조합)
            searchTitle = "쇼핑 검색 결과: ${queryList.query}",
            // 마지막 업데이트 시간
            lastUpdated = response.lastBuildDate,
        )
    }

    fun getRecentSearches(userId: String): Flow<List<SearchHistory>> {
        return searchHistoryDao.getRecentSearches(userId)
    }

    suspend fun insertSearchHistory(searchHistory: SearchHistory): Long {
        return searchHistoryDao.insert(searchHistory)
    }

    suspend fun deleteSearchHistory(searchHistory: SearchHistory) {
        searchHistoryDao.delete(searchHistory)
    }

    suspend fun clearAllSearchHistory(userId: String) {
        searchHistoryDao.clearAll(userId)
    }

    suspend fun saveSearchToHistory(userId: String, queryList: articleQueryList, searchResult: SearchResult) {
        val searchHistory = SearchHistory(
            userId = userId,
            searchKeyword = queryList.query,
            searchedAt = Date(),
            resultCount = searchResult.totalCount,
            searchFilters = Gson().toJson(queryList), // 필터 정보를 JSON으로 저장
            categoryFilter = queryList.filter
        )
        searchHistoryDao.insert(searchHistory)
    }

    suspend fun saveArticles(searchResult: SearchResult) {
        val products = searchResult.products
        productDao.insert(products)
    }

    suspend fun fetchAndSaveArticles(queryList: articleQueryList) {
        val searchResult = getArticles(queryList)
        saveArticles(searchResult)
    }
}

fun generateCacheKey(queryList: articleQueryList): String {
    return "${queryList.query}_${queryList.page}_${queryList.pageSize}"
//    해쉬 값 암호화
//    return "${queryList.query}_${queryList.page}_${queryList.pageSize}".hashCode().toString()
}

// 검색 결과를 담는 도메인 모델
data class SearchResult(
    val totalCount: Int,
    val currentPage: Int,
    val pageSize: Int,
    val hasNext: Boolean,
    val products: List<Product>,
    val searchTitle: String,
    val lastUpdated: String
)