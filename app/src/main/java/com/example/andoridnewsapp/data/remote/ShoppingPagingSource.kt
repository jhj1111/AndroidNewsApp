package com.example.andoridnewsapp.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.andoridnewsapp.BuildConfig
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.remote.api.ShoppingApi
import retrofit2.HttpException
import java.io.IOException

private const val NAVER_STARTING_PAGE_INDEX = 1

class ShoppingPagingSource(
    private val shoppingApi: ShoppingApi,
    private val query: String,
    private val sort: String
) : PagingSource<Int, Product>() {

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
            val nextKey = if (products.isEmpty()) {
                null
            } else {
                // Naver API's start parameter is 1-based
                start + display
            }
            LoadResult.Page(
                data = products,
                prevKey = if (start == NAVER_STARTING_PAGE_INDEX) null else start - display,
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
