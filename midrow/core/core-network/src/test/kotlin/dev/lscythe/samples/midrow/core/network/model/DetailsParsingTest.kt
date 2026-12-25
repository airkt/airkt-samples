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

package dev.lscythe.samples.midrow.core.network.model

import dev.lscythe.samples.midrow.core.network.model.common.NetworkCredits
import dev.lscythe.samples.midrow.core.network.model.movie.NetworkMovie
import dev.lscythe.samples.midrow.core.network.model.tvshow.NetworkTvShowDetails
import dev.lscythe.samples.midrow.core.network.util.defaultJson
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DetailsParsingTest : FunSpec({
    test("reads a TV show whose next episode has no production code yet") {
        val details = defaultJson.decodeFromString<NetworkTvShowDetails>(TvShowWithNewEpisode)

        details.name shouldBe "Harbor Lights"
    }

    test("reads people TMDB has no department for") {
        val credits = defaultJson.decodeFromString<NetworkCredits>(CreditsWithoutDepartments)

        credits.cast.single().name shouldBe "Ada"
        credits.crew.single().name shouldBe "Ben"
    }

    listOf(
        "empty" to """"release_date": "",""",
        "null" to """"release_date": null,""",
        "missing" to ""
    ).forEach { (kind, releaseDate) ->
        test("reads a movie whose release date is $kind") {
            val movie = defaultJson.decodeFromString<NetworkMovie>(movieWith(releaseDate))

            movie.releaseDate shouldBe null
        }
    }
})

private fun movieWith(releaseDate: String) = """
{
  $releaseDate "id": 3, "title": "Untitled Harvest Project", "overview": "", "popularity": 1.0,
  "adult": false, "genre_ids": [], "original_title": "", "original_language": "en",
  "vote_average": 0.0, "vote_count": 0, "poster_path": null, "backdrop_path": null, "video": false
}
"""

private const val TvShowWithNewEpisode = """
{
  "id": 1, "name": "Harbor Lights", "adult": false, "backdrop_path": null, "created_by": [],
  "credits": { "cast": [], "crew": [] }, "episode_run_time": [], "first_air_date": "2026-12-15",
  "genres": [], "homepage": "", "in_production": true, "languages": ["en"],
  "last_air_date": "2026-12-22", "last_episode_to_air": null, "networks": [],
  "next_episode_to_air": {
    "id": 2, "name": "Episode 3", "overview": "", "vote_average": 0.0, "vote_count": 0,
    "air_date": "2026-12-29", "episode_number": 3, "production_code": null, "runtime": null,
    "season_number": 1, "show_id": 1, "still_path": null
  },
  "number_of_episodes": 8, "number_of_seasons": 1, "origin_country": ["GB"],
  "original_language": "en", "original_name": "Harbor Lights", "overview": "", "popularity": 1.0,
  "poster_path": null, "production_companies": [], "production_countries": [], "seasons": [],
  "spoken_languages": [], "status": "Returning Series", "tagline": "", "type": "Scripted",
  "vote_average": 8.8, "vote_count": 49
}
"""

private const val CreditsWithoutDepartments = """
{
  "cast": [{
    "id": 1, "name": "Ada", "adult": false, "character": "Self", "credit_id": "a",
    "known_for_department": null, "order": 0, "original_name": "Ada", "popularity": 1.0
  }],
  "crew": [{
    "id": 2, "name": "Ben", "adult": false, "credit_id": "b", "department": "Sound", "job": "Mixer",
    "known_for_department": null, "original_name": "Ben", "popularity": 1.0
  }]
}
"""
