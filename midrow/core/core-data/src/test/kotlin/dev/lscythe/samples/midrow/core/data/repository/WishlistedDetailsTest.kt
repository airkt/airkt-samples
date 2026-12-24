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

package dev.lscythe.samples.midrow.core.data.repository

import dev.lscythe.samples.midrow.core.common.result.HttpException
import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.database.model.common.Credits
import dev.lscythe.samples.midrow.core.database.model.movie.MovieDetailsEntity
import dev.lscythe.samples.midrow.core.database.source.MovieDetailsDatabaseDataSource
import dev.lscythe.samples.midrow.core.database.source.WishlistDatabaseDataSource
import dev.lscythe.samples.midrow.core.domain.model.MovieDetailsModel
import dev.lscythe.samples.midrow.core.network.api.service.MovieService
import dev.lscythe.samples.midrow.core.network.source.MovieDetailsNetworkDataSource
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last

class WishlistedDetailsTest : FunSpec({
    test("a movie TMDB has deleted keeps its saved copy, in wishlist order") {
        val database = mockk<MovieDetailsDatabaseDataSource> {
            every { getByIds(any()) } returns flowOf(listOf(savedMovie(id = 1), savedMovie(id = 2)))
            coEvery { deleteAndInsertAll(any()) } just runs
        }
        val service = mockk<MovieService> {
            coEvery { getDetailsById(any(), any()) } returns MidrowResult.failure(
                HttpException(statusCode = 404, statusMessage = null, url = null)
            )
        }
        val wishlist = mockk<WishlistDatabaseDataSource> {
            coEvery { isMovieWishlisted(any()) } returns true
        }
        val repository = MovieDetailsRepositoryImpl(
            database,
            MovieDetailsNetworkDataSource(service),
            wishlist
        )

        repository.getByIds(listOf(2, 1)).last()
            .shouldBeInstanceOf<MidrowResult.Success<List<MovieDetailsModel>>>()
            .value.map(MovieDetailsModel::id) shouldBe listOf(2, 1)
    }
})

private fun savedMovie(id: Int) = MovieDetailsEntity(
    id = id,
    adult = false,
    backdropPath = null,
    budget = 0,
    genres = emptyList(),
    homepage = null,
    imdbId = null,
    originalLanguage = "en",
    originalTitle = "Saved $id",
    overview = "",
    popularity = 0.0,
    posterPath = null,
    releaseDate = null,
    revenue = 0,
    runtime = null,
    status = "Released",
    tagline = null,
    title = "Saved $id",
    video = false,
    voteAverage = 0.0,
    voteCount = 0,
    credits = Credits(cast = emptyList(), crew = emptyList())
)
