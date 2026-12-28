/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.galepod.ui.tooling

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.domain.testing.PreviewEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.ui.home.HomeCategory
import dev.lscythe.samples.galepod.ui.shared.Dock
import dev.lscythe.samples.galepod.ui.shared.EmptyState
import dev.lscythe.samples.galepod.ui.shared.EpisodeListItem
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowStatus
import dev.lscythe.samples.galepod.ui.shared.ErrorBanner
import dev.lscythe.samples.galepod.ui.shared.FollowButton
import dev.lscythe.samples.galepod.ui.shared.GalepodMenu
import dev.lscythe.samples.galepod.ui.shared.GalepodMenuItem
import dev.lscythe.samples.galepod.ui.shared.GalepodSnackbar
import dev.lscythe.samples.galepod.ui.shared.HomeTabs
import dev.lscythe.samples.galepod.ui.shared.LoadingShape
import dev.lscythe.samples.galepod.ui.shared.MainButton
import dev.lscythe.samples.galepod.ui.shared.MainButtonStyle
import dev.lscythe.samples.galepod.ui.shared.MiniPlayerBar
import dev.lscythe.samples.galepod.ui.shared.PodcastCard
import dev.lscythe.samples.galepod.ui.shared.RefreshLine
import dev.lscythe.samples.galepod.ui.shared.RoundIconButton
import dev.lscythe.samples.galepod.ui.shared.SearchField
import dev.lscythe.samples.galepod.ui.shared.SearchFieldButton
import dev.lscythe.samples.galepod.ui.shared.SectionTitle
import dev.lscythe.samples.galepod.ui.shared.SockBar
import dev.lscythe.samples.galepod.ui.shared.Spinner
import dev.lscythe.samples.galepod.ui.shared.TopicChip
import java.time.Duration

@Preview(widthDp = 390, heightDp = 3000)
@Composable
fun PartsDarkPreview() = GalepodTheme(darkTheme = true) { Parts() }

@Preview(widthDp = 390, heightDp = 3000)
@Composable
fun PartsLightPreview() = GalepodTheme(darkTheme = false) { Parts() }

private val RowStates = listOf(
    EpisodeRowState(EpisodeRowStatus.NotStarted, minutes = 38),
    EpisodeRowState(EpisodeRowStatus.NotStarted, minutes = null),
    EpisodeRowState(EpisodeRowStatus.Started, minutes = 12, playedFraction = 0.7f),
    EpisodeRowState(EpisodeRowStatus.Played, minutes = null),
    EpisodeRowState(EpisodeRowStatus.Playing, minutes = 17),
    EpisodeRowState(EpisodeRowStatus.Loading, minutes = 17),
    EpisodeRowState(EpisodeRowStatus.Paused, minutes = 17, playedFraction = 0.6f),
)

@Composable
private fun Parts() {
    val colors = GalepodTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .background(colors.ground)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 48.dp),
    ) {
        Row(Modifier.padding(horizontal = 20.dp)) {
            SearchFieldButton(onClick = {}, modifier = Modifier.weight(1f))
        }
        SearchField(rememberTextFieldState("deep"), onBack = {}, modifier = Modifier.padding(horizontal = 16.dp))
        RefreshLine()
        ErrorBanner(message = "Couldn't refresh your podcasts.", onRetry = {}, onDismiss = {})
        GalepodSnackbar("Episode added to your queue")
        Bars()
        ButtonsAndChips()
        Cards()
        SectionTitle("Latest episodes")
        Column {
            RowStates.forEach { EpisodeRow(it, showPodcast = true) }
            EpisodeRow(RowStates.first(), showPodcast = false)
        }
        LoadingShapes()
        EmptyState(
            heading = "No podcasts loaded",
            text = "Check your internet connection and tap Retry.",
            action = { MainButton("Retry", onClick = {}, icon = R.drawable.ic_refresh) },
        )
        DockWithMiniPlayer()
    }
}

@Composable
private fun Bars() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GalepodTheme.colors.sky)
            .padding(20.dp),
    ) {
        SockBar(played = 0.675f, loaded = 0.8f, hasHandle = true)
        SockBar(played = 0f, loaded = 0f, hasHandle = false)
    }
}

@Composable
private fun ButtonsAndChips() {
    var isMenuOpen by remember { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 20.dp),
    ) {
        MainButton("Follow", onClick = {}, icon = R.drawable.ic_add)
        MainButton("Clear", onClick = {}, style = MainButtonStyle.Quiet)
        MainButton("Following", onClick = {}, icon = R.drawable.ic_check, style = MainButtonStyle.Outlined)
        TopicChip("Science", isSelected = true, onClick = {})
        TopicChip("Comedy", isSelected = false, onClick = {})
        FollowButton("Deep Field Notes", isFollowed = false, onClick = {})
        FollowButton("Deep Field Notes", isFollowed = true, onClick = {})
        Spinner(GalepodTheme.colors.signal, Modifier.size(48.dp))
        Box {
            RoundIconButton(R.drawable.ic_more_vert, "More", onClick = { isMenuOpen = true })
            GalepodMenu(isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                GalepodMenuItem(R.drawable.ic_playlist_add, "Add to queue", onClick = {})
                GalepodMenuItem(R.drawable.ic_check, "Mark as played", onClick = {})
                GalepodMenuItem(R.drawable.ic_share, "Share episode", onClick = {})
            }
        }
    }
}

@Composable
private fun Cards() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        PreviewPodcasts.take(3).forEach { podcast ->
            PodcastCard(podcast, width = 148.dp, onClick = {}, onToggleFollow = {}, showsLastUpdate = podcast.isSubscribed == true)
        }
    }
}

@Composable
private fun EpisodeRow(state: EpisodeRowState, showPodcast: Boolean) {
    EpisodeListItem(
        episode = PreviewEpisodes.first(),
        podcast = PreviewPodcasts.first(),
        state = state,
        onClick = {},
        onPlayClick = {},
        onQueueEpisode = {},
        onTogglePlayed = { _, _ -> },
        showPodcast = showPodcast,
        showSummary = !showPodcast,
    )
}

@Composable
private fun LoadingShapes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 20.dp),
    ) {
        LoadingShape(Modifier.size(104.dp, 40.dp))
        LoadingShape(Modifier.size(92.dp, 40.dp))
    }
}

@Composable
private fun DockWithMiniPlayer() {
    Dock(
        hasMiniPlayer = true,
        miniPlayer = {
            MiniPlayerBar(
                playerState = EpisodePlayerState(
                    currentEpisode = PlayerEpisode(PreviewPodcasts.first(), PreviewEpisodes.first())
                        .copy(duration = Duration.ofMinutes(52)),
                    isPlaying = true,
                    timeElapsed = Duration.ofMinutes(35),
                    duration = Duration.ofMinutes(52),
                ),
                onOpenPlayer = {},
                onTogglePlayPause = {},
                onDismiss = {},
                enableSharedTransition = false,
            )
        },
        onHeightChange = {},
        tabs = { HomeTabs(selected = HomeCategory.Discover, onSelect = {}) },
    )
}
