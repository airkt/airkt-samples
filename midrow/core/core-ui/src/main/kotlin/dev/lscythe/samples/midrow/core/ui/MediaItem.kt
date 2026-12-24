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

package dev.lscythe.samples.midrow.core.ui

import androidx.compose.runtime.Immutable
import dev.lscythe.samples.midrow.core.model.Genre
import dev.lscythe.samples.midrow.core.model.Movie
import dev.lscythe.samples.midrow.core.model.TvShow
import kotlinx.datetime.LocalDate

/** A movie or a TV show as the cards and rows draw it. */
@Immutable
data class MediaItem(
    val id: Int,
    val title: String,
    val overview: String,
    val date: LocalDate?,
    val genres: List<Genre>,
    val rating: Double,
    val posterPath: String?,
    val backdropPath: String?
)

fun Movie.asMediaItem() = MediaItem(
    id = id,
    title = title,
    overview = overview,
    date = releaseDate,
    genres = genres,
    rating = voteAverage,
    posterPath = posterPath,
    backdropPath = backdropPath
)

fun TvShow.asMediaItem() = MediaItem(
    id = id,
    title = name,
    overview = overview,
    date = firstAirDate,
    genres = genres,
    rating = voteAverage,
    posterPath = posterPath,
    backdropPath = backdropPath
)
