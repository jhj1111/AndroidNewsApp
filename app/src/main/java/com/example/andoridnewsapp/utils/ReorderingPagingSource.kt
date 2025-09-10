package com.example.andoridnewsapp.utils

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.andoridnewsapp.BuildConfig
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.UserInteraction
import com.example.andoridnewsapp.data.local.entry.UserPreference
import com.example.andoridnewsapp.data.remote.api.ShoppingApi
import retrofit2.HttpException
import java.io.IOException

private const val NAVER_STARTING_PAGE_INDEX_REORDERING = 1

class ReorderingPagingSource(
    private val shoppingApi: ShoppingApi,
    private val query: String,
    private val sort: String,
    private val preferences: List<UserPreference>,
    private val userInteractions: List<UserInteraction>,
    private val userId: String
) : PagingSource<Int, Product>() {

    private val recommendationAlgorithm = RecommendationAlgorithm(
        preferences, userInteractions, userId
    )

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val start = params.key ?: NAVER_STARTING_PAGE_INDEX
        val display = params.loadSize

        return try {
            val response = shoppingApi.getArticles(
                clientId = BuildConfig.NAVER_CLIENT_ID,
                clientSecret = BuildConfig.NAVER_CLIENT_SECRET,
                query = query,
                display = display,
                start = start,
                sort = sort
            )

            val products = response.items.map { it.toEntity() }

            // 추천 알고리즘 적용
            val scoredProducts = recommendationAlgorithm.calculateProductScores(products)
            val reorderedProducts = scoredProducts.map { it.product }

            LoadResult.Page(
                data = reorderedProducts,
                prevKey = if (start == NAVER_STARTING_PAGE_INDEX) null else start - display,
                nextKey = if (response.items.isEmpty()) null else start + display
            )
        } catch (exception: IOException) {
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(state.config.pageSize)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(state.config.pageSize)
        }
    }

    companion object {
        private const val NAVER_STARTING_PAGE_INDEX = 1
    }
}