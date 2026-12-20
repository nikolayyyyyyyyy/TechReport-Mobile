package com.example.techreport_mobile.data.repository.visitations

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.techreport_mobile.data.model.AppErrorException
import com.example.techreport_mobile.data.model.Visitation

class VisitationPagingSource(
    private val loadPage: suspend (page: Int) -> VisitationsResult
): PagingSource<Int, Visitation>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Visitation> {
        val page = params.key ?: 1

        return when (val result = loadPage(page)) {
            is VisitationsResult.Success -> LoadResult.Page(
                data = result.page.visitations,
                prevKey = null,
                nextKey = if (result.page.hasNextPage) page + 1 else null
            )

            is VisitationsResult.Error -> LoadResult.Error(
                AppErrorException(result.error)
            )
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Visitation>): Int? {
        return null
    }

}