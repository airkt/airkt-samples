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

package dev.lscythe.samples.midrow.core.data.mapper

import dev.lscythe.samples.midrow.core.database.model.common.Genre
import dev.lscythe.samples.midrow.core.domain.model.GenreModel
import dev.lscythe.samples.midrow.core.network.model.common.NetworkGenre
import dev.lscythe.samples.midrow.core.network.model.common.NetworkGenreWithId

internal fun List<NetworkGenre>.asGenres() = map(NetworkGenre::id).asGenres()

@JvmName("intListAsGenres")
internal fun List<Int>.asGenres() = mapNotNull(Int::asGenre)

@JvmName("intListAsGenreModels")
internal fun List<Int>.asGenreModels() = mapNotNull(Int::asGenreModel)

internal fun Genre.asGenreModel() = GenreModel[genreName]
internal fun List<Genre>.asGenreModels() = map(Genre::asGenreModel)

private fun Int.asGenre() = NetworkGenreWithId[this]?.let { Genre[it.genreName] }
private fun Int.asGenreModel() = NetworkGenreWithId[this]?.let { GenreModel[it.genreName] }
