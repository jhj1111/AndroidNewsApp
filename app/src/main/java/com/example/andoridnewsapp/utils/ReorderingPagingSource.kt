package com.example.andoridnewsapp.utils

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.andoridnewsapp.BuildConfig
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.UserPreference
import com.example.andoridnewsapp.data.remote.api.ShoppingApi
import retrofit2.HttpException
import java.io.IOException

private const val NAVER_STARTING_PAGE_INDEX_REORDERING = 1

class ReorderingPagingSource(
    private val shoppingApi: ShoppingApi,
    private val query: String,
    private val sort: String,
    private val preferences: List<UserPreference>
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val start = params.key ?: NAVER_STARTING_PAGE_INDEX_REORDERING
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

            val reorderedProducts = if (preferences.isEmpty()) {
                products
            } else {
                val (preferred, other) = products.partition { product ->
                    preferences.any { pref ->
                        (pref.brand != null && pref.brand == product.brand)
//                                || (pref.category1 != null && pref.category1 == product.category1 && pref.category2 != null && pref.category2 == product.category2)
//                                || (pref.category3 != null && pref.category3 == product.category3)
                    }
                }
                preferred + other
            }

            val nextKey = if (products.isEmpty()) {
                null
            } else {
                start + display
            }
            LoadResult.Page(
                data = reorderedProducts,
                prevKey = if (start == NAVER_STARTING_PAGE_INDEX_REORDERING) null else start - display,
                nextKey = nextKey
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
}
