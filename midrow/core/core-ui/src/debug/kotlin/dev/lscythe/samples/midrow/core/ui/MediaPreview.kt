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

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.Genre
import dev.lscythe.samples.midrow.core.model.UserMessage
import kotlinx.datetime.LocalDate

@Preview(name = "Light", widthDp = 390)
@Preview(name = "Dark", widthDp = 390, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun CardsPreview() {
    PreviewColumn {
        MidrowSection(titleResourceId = R.string.upcoming_movies, onSeeAllClick = {}) {
            MidrowRail(items = listOf(QuietKiln, Untitled)) { MidrowUpcomingCard(it, onClick = {}) }
        }
        MidrowSection(titleResourceId = R.string.top_rated, onSeeAllClick = {}) {
            MidrowRankedList(items = listOf(QuietKiln, Untitled), onClick = {})
        }
        MidrowSection(titleResourceId = R.string.most_popular, onSeeAllClick = {}) {
            MidrowRail(items = List(4) { QuietKiln }) { MidrowPosterCard(it, onClick = {}) }
        }
        MidrowSection(titleResourceId = R.string.now_playing, onSeeAllClick = {}) {
            MidrowRail(items = List(4) { QuietKiln }) { MidrowWideCard(it, onClick = {}) }
        }
        MidrowListRow(modifier = Modifier.padding(horizontal = 20.dp), item = QuietKiln, onClick = {})
        MidrowListRow(modifier = Modifier.padding(horizontal = 20.dp), item = Untitled, onClick = {})
        MidrowRail(items = List(5) { it }) { MidrowPersonTile("Ada Marlowe", "Nell", null) }
    }
}

@Preview(name = "Light", widthDp = 390)
@Preview(name = "Dark", widthDp = 390, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun StatesPreview() {
    PreviewColumn {
        var query by remember { mutableStateOf("kiln") }
        MidrowSearchField(
            modifier = Modifier.padding(horizontal = 20.dp),
            query = query,
            onQueryChange = { query = it }
        )
        MidrowErrorView(
            modifier = Modifier.height(480.dp),
            message = UserMessage(R.string.no_internet_connection),
            onRetry = {},
            onOfflineModeClick = {}
        )
        MidrowErrorCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            message = UserMessage(R.string.unknown_error),
            onRetry = {}
        )
        MidrowSectionHeaderSkeleton()
        MidrowPosterRailSkeleton()
        MidrowRankedRowSkeleton(modifier = Modifier.padding(horizontal = 20.dp))
        MidrowListRowSkeleton(modifier = Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun PreviewColumn(content: @Composable () -> Unit) {
    MidrowTheme {
        Column(
            modifier = Modifier
                .background(MidrowTheme.colors.ground)
                .padding(vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            content()
        }
    }
}

private val QuietKiln = MediaItem(
    id = 1,
    title = "The Quiet Kiln",
    overview = "A potter returns to the village that forgot her, and finds the kiln still warm.",
    date = LocalDate(2026, 9, 18),
    genres = listOf(Genre(R.string.drama), Genre(R.string.mystery)),
    rating = 8.4,
    posterPath = null,
    backdropPath = null
)

private val Untitled = QuietKiln.copy(
    id = 2,
    title = "A title so long that it has to be cut off before it reaches the edge",
    overview = "",
    date = null,
    genres = emptyList(),
    rating = 0.0
)
