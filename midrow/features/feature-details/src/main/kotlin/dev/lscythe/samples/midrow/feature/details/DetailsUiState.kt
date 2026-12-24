/*
 * Copyright 2022 Afig Aliyev
 * Modified by AirKt for Midrow, 2026.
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

package dev.lscythe.samples.midrow.feature.details

import dev.lscythe.samples.midrow.core.model.Credits
import dev.lscythe.samples.midrow.core.model.Genre
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.model.MovieDetails
import dev.lscythe.samples.midrow.core.model.TvShowDetails
import dev.lscythe.samples.midrow.core.model.UserMessage

data class DetailsUiState(
    val mediaType: MediaType.Details,
    val movie: MovieDetails? = null,
    val tvShow: TvShowDetails? = null,
    val isLoading: Boolean = false,
    val userMessage: UserMessage? = null,
    val error: Throwable? = null
)

internal val DetailsUiState.title: TitleDetails?
    get() = movie?.asTitleDetails() ?: tvShow?.asTitleDetails()

internal data class TitleDetails(
    val name: String,
    val overview: String,
    val year: Int?,
    val runtime: Int,
    val genres: List<Genre>,
    val rating: Double,
    val posterPath: String?,
    val backdropPath: String?,
    val credits: Credits,
    val isWishlisted: Boolean
)

private fun MovieDetails.asTitleDetails() = TitleDetails(
    name = title,
    overview = overview,
    year = releaseDate?.year,
    runtime = runtime,
    genres = genres,
    rating = voteAverage,
    posterPath = posterPath,
    backdropPath = backdropPath,
    credits = credits,
    isWishlisted = isWishlisted
)

private fun TvShowDetails.asTitleDetails() = TitleDetails(
    name = name,
    overview = overview,
    year = firstAirDate?.year,
    runtime = episodeRunTime,
    genres = genres,
    rating = voteAverage,
    posterPath = posterPath,
    backdropPath = backdropPath,
    credits = credits,
    isWishlisted = isWishlisted
)
