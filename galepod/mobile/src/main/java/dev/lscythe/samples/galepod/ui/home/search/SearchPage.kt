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

package dev.lscythe.samples.galepod.ui.home.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.model.PodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.home.SearchResults
import dev.lscythe.samples.galepod.ui.shared.DockSnackbarGap
import dev.lscythe.samples.galepod.ui.shared.EmptyState
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowStatus
import dev.lscythe.samples.galepod.ui.shared.GalepodSnackbarHost
import dev.lscythe.samples.galepod.ui.shared.RoundIconButton
import dev.lscythe.samples.galepod.ui.shared.SearchField
import dev.lscythe.samples.galepod.ui.shared.SectionTitle
import dev.lscythe.samples.galepod.ui.shared.Spinner
import dev.lscythe.samples.galepod.ui.shared.focusRing
import dev.lscythe.samples.galepod.ui.shared.linesUnlessLargeText
import dev.lscythe.samples.galepod.ui.shared.pressable
import dev.lscythe.samples.galepod.util.pageInsets

@Composable
fun SearchPage(
    query: String,
    results: SearchResults,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldState = rememberTextFieldState()
    val focusRequester = remember { FocusRequester() }
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)

    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentOnQueryChange(it) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GalepodTheme.colors.ground)
            .windowInsetsPadding(pageInsets())
            .imePadding(),
    ) {
        Column {
            SearchField(
                state = fieldState,
                onBack = onClose,
                modifier = Modifier.padding(horizontal = 16.dp),
                fieldModifier = Modifier.focusRequester(focusRequester),
            )
            val trimmedQuery = query.trim()
            when {
                trimmedQuery.isEmpty() -> EmptyState(
                    heading = stringResource(R.string.search_empty_prompt),
                    image = R.drawable.windsock_flying,
                    modifier = Modifier.fillMaxSize(),
                )

                results.podcasts.isNotEmpty() || results.episodes.isNotEmpty() ->
                    SearchResultList(results, rowState, onPodcastClick, onEpisodeClick, onPlayClick)

                results.query == trimmedQuery -> EmptyState(
                    heading = stringResource(R.string.search_no_results, trimmedQuery),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        GalepodSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = DockSnackbarGap),
        )
    }
}

@Composable
private fun SearchResultList(
    results: SearchResults,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
) {
    LazyColumn(
        contentPadding = WindowInsets.navigationBars.asPaddingValues(),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (results.podcasts.isNotEmpty()) {
            item(key = "header_podcasts", contentType = "search_header") {
                SectionTitle(stringResource(R.string.search_section_podcasts), Modifier.padding(top = 16.dp))
            }
            items(
                items = results.podcasts,
                key = { "podcast_${it.uri}" },
                contentType = { "search_podcast" },
            ) { podcast ->
                SearchRow(
                    imageUrl = podcast.imageUrl,
                    title = podcast.title,
                    detail = podcast.author,
                    onClick = { onPodcastClick(podcast) },
                )
            }
        }
        if (results.episodes.isNotEmpty()) {
            item(key = "header_episodes", contentType = "search_header") {
                SectionTitle(stringResource(R.string.search_section_episodes), Modifier.padding(top = 16.dp))
            }
            items(
                items = results.episodes,
                key = { "episode_${it.episode.uri}" },
                contentType = { "search_episode" },
            ) { item ->
                SearchRow(
                    imageUrl = item.podcast.imageUrl,
                    title = item.episode.title,
                    detail = item.podcast.title,
                    onClick = { onEpisodeClick(item.episode) },
                ) {
                    EpisodePlayButton(rowState(item.episode).status, onClick = { onPlayClick(item.toPlayerEpisode()) })
                }
            }
        }
    }
}

private fun PodcastToEpisodeInfo.toPlayerEpisode() = PlayerEpisode(podcastInfo = podcast, episodeInfo = episode)

@Composable
private fun SearchRow(imageUrl: String, title: String, detail: String, onClick: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .focusRing(RectangleShape, gap = (-3).dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        PodcastImage(
            podcastImageUrl = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .clip(MaterialTheme.shapes.small),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = GalepodType.searchTitle,
                maxLines = linesUnlessLargeText(2),
                overflow = TextOverflow.Ellipsis,
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    style = GalepodType.caption,
                    color = GalepodTheme.colors.textQuiet,
                    maxLines = linesUnlessLargeText(1),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing()
    }
}

@Composable
private fun EpisodePlayButton(status: EpisodeRowStatus, onClick: () -> Unit) {
    val colors = GalepodTheme.colors
    val pauseLabel = stringResource(R.string.cd_pause)
    when (status) {
        EpisodeRowStatus.Loading -> Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .pressable(CircleShape, colors.signal, onClick)
                .semantics { contentDescription = pauseLabel },
        ) {
            Spinner(colors.onSignal, Modifier.size(20.dp), strokeWidth = 2.5.dp)
        }

        EpisodeRowStatus.Playing -> RoundIconButton(
            icon = R.drawable.ic_pause,
            label = pauseLabel,
            onClick = onClick,
            fill = colors.signal,
            tint = colors.onSignal,
        )

        else -> RoundIconButton(
            icon = R.drawable.ic_play_arrow,
            label = stringResource(R.string.cd_play),
            onClick = onClick,
            fill = colors.fill,
            tint = colors.text,
        )
    }
}
