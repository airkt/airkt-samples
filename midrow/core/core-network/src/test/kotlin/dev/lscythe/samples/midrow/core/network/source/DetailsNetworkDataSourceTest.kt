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

package dev.lscythe.samples.midrow.core.network.source

import dev.lscythe.samples.midrow.core.common.result.HttpException
import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.network.api.service.MovieService
import dev.lscythe.samples.midrow.core.network.api.service.TvShowService
import dev.lscythe.samples.midrow.core.network.model.movie.NetworkMovieDetails
import dev.lscythe.samples.midrow.core.network.model.tvshow.NetworkTvShowDetails
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.mockk

class DetailsNetworkDataSourceTest : FunSpec({
    test("skips a movie TMDB has deleted and returns the others") {
        val saved = mockk<NetworkMovieDetails>()
        val service = mockk<MovieService> {
            coEvery { getDetailsById(DELETED_ID, any()) } returns httpFailure(statusCode = 404)
            coEvery { getDetailsById(SAVED_ID, any()) } returns MidrowResult.success(saved)
        }

        val result = MovieDetailsNetworkDataSource(service).getByIds(listOf(DELETED_ID, SAVED_ID))

        result.shouldBeInstanceOf<MidrowResult.Success<List<NetworkMovieDetails>>>()
            .value shouldBe listOf(saved)
    }

    test("skips a TV show TMDB has deleted and returns the others") {
        val saved = mockk<NetworkTvShowDetails>()
        val service = mockk<TvShowService> {
            coEvery { getDetailsById(DELETED_ID, any()) } returns httpFailure(statusCode = 404)
            coEvery { getDetailsById(SAVED_ID, any()) } returns MidrowResult.success(saved)
        }

        val result = TvShowDetailsNetworkDataSource(service).getByIds(listOf(DELETED_ID, SAVED_ID))

        result.shouldBeInstanceOf<MidrowResult.Success<List<NetworkTvShowDetails>>>()
            .value shouldBe listOf(saved)
    }

    test("still fails for any other error") {
        val service = mockk<MovieService> {
            coEvery { getDetailsById(any(), any()) } returns httpFailure(statusCode = 500)
        }

        MovieDetailsNetworkDataSource(service).getByIds(listOf(SAVED_ID))
            .shouldBeInstanceOf<MidrowResult.Failure<List<NetworkMovieDetails>>>()
    }
})

private const val DELETED_ID = 1
private const val SAVED_ID = 2

private fun <T> httpFailure(statusCode: Int): MidrowResult<T> =
    MidrowResult.failure(HttpException(statusCode = statusCode, statusMessage = null, url = null))
