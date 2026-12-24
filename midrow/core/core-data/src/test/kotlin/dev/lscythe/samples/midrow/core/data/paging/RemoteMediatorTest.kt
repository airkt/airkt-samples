/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.midrow.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.MediatorResult
import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.database.model.common.MediaType
import dev.lscythe.samples.midrow.core.database.model.movie.MovieEntity
import dev.lscythe.samples.midrow.core.database.model.movie.MovieRemoteKeyEntity
import dev.lscythe.samples.midrow.core.database.model.tvshow.TvShowEntity
import dev.lscythe.samples.midrow.core.database.source.MovieDatabaseDataSource
import dev.lscythe.samples.midrow.core.database.source.TvShowDatabaseDataSource
import dev.lscythe.samples.midrow.core.network.source.MovieNetworkDataSource
import dev.lscythe.samples.midrow.core.network.source.TvShowNetworkDataSource
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class RemoteMediatorTest : FunSpec({
    test("a movie row without a remote key doesn't stop the next page or a refresh") {
        val database = mockk<MovieDatabaseDataSource> {
            coEvery { getRemoteKeyByIdAndMediaType(any(), any()) } returns null
        }
        val network = mockk<MovieNetworkDataSource> {
            coEvery { getByMediaType(any(), any()) } returns MidrowResult.failure(IOException())
        }
        val mediator = MovieRemoteMediator(database, network, MediaType.Movie.Popular)
        val state = stateOf(mockk<MovieEntity> { every { networkId } returns TITLE_ID })

        mediator.load(LoadType.APPEND, state)
            .shouldBeInstanceOf<MediatorResult.Success>()
            .endOfPaginationReached shouldBe false
        mediator.load(LoadType.REFRESH, state).shouldBeInstanceOf<MediatorResult.Error>()
    }

    test("a TV show row without a remote key doesn't stop the next page or a refresh") {
        val database = mockk<TvShowDatabaseDataSource> {
            coEvery { getRemoteKeyByIdAndMediaType(any(), any()) } returns null
        }
        val network = mockk<TvShowNetworkDataSource> {
            coEvery { getByMediaType(any(), any()) } returns MidrowResult.failure(IOException())
        }
        val mediator = TvShowRemoteMediator(database, network, MediaType.TvShow.Popular)
        val state = stateOf(mockk<TvShowEntity> { every { networkId } returns TITLE_ID })

        mediator.load(LoadType.APPEND, state)
            .shouldBeInstanceOf<MediatorResult.Success>()
            .endOfPaginationReached shouldBe false
        mediator.load(LoadType.REFRESH, state).shouldBeInstanceOf<MediatorResult.Error>()
    }

    test("a refresh starts at the first page, so the saved order stays TMDB's order") {
        val database = mockk<MovieDatabaseDataSource> {
            coEvery { getRemoteKeyByIdAndMediaType(any(), any()) } returns MovieRemoteKeyEntity(
                id = TITLE_ID,
                mediaType = MediaType.Movie.Popular,
                prevPage = 3,
                nextPage = 5
            )
        }
        val network = mockk<MovieNetworkDataSource> {
            coEvery { getByMediaType(any(), any()) } returns MidrowResult.failure(IOException())
        }
        val state = stateOf(mockk<MovieEntity> { every { networkId } returns TITLE_ID })

        MovieRemoteMediator(database, network, MediaType.Movie.Popular)
            .load(LoadType.REFRESH, state)

        coVerify(exactly = 1) { network.getByMediaType(any(), page = 1) }
    }
})

private const val TITLE_ID = 7

private fun <T : Any> stateOf(row: T) = PagingState(
    pages = listOf(PagingSource.LoadResult.Page<Int, T>(listOf(row), prevKey = null, nextKey = null)),
    anchorPosition = 0,
    config = PagingConfig(pageSize = 20),
    leadingPlaceholderCount = 0
)
