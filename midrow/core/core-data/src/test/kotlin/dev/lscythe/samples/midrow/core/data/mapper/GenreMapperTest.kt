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

package dev.lscythe.samples.midrow.core.data.mapper

import dev.lscythe.samples.midrow.core.database.model.common.Genre
import dev.lscythe.samples.midrow.core.domain.model.GenreModel
import dev.lscythe.samples.midrow.core.network.model.common.NetworkGenre
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class GenreMapperTest : FunSpec({
    test("leaves out a genre id the app doesn't know") {
        listOf(DRAMA_ID, UNKNOWN_ID).asGenres() shouldBe listOf(Genre.DRAMA)
        listOf(DRAMA_ID, UNKNOWN_ID).asGenreModels() shouldBe listOf(GenreModel.DRAMA)
    }

    test("leaves out an unknown genre of a title's details") {
        val genres = listOf(
            NetworkGenre(id = UNKNOWN_ID, name = "New"),
            NetworkGenre(id = DRAMA_ID, name = "Drama")
        )

        genres.asGenres() shouldBe listOf(Genre.DRAMA)
    }
})

private const val DRAMA_ID = 18
private const val UNKNOWN_ID = 424242
