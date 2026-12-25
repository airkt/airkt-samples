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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lscythe.samples.midrow.core.designsystem.component.LocalSnackbarHostState
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSnackbarHost
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSwipeRefresh
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.ui.Artwork
import dev.lscythe.samples.midrow.core.ui.ArtworkSize
import dev.lscythe.samples.midrow.core.ui.MidrowBackButton
import dev.lscythe.samples.midrow.core.ui.MidrowContentOrError
import dev.lscythe.samples.midrow.core.ui.SnackbarUserMessageHandler
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.core.ui.wideArtwork
import dev.lscythe.samples.midrow.feature.details.components.ArtworkSkeleton
import dev.lscythe.samples.midrow.feature.details.components.TitleArtwork
import dev.lscythe.samples.midrow.feature.details.components.TitleContent
import dev.lscythe.samples.midrow.feature.details.components.TitleContentSkeleton
import dev.lscythe.samples.midrow.feature.details.components.WishlistButton

@Composable
internal fun DetailsRoute(
    onBackButtonClick: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SnackbarUserMessageHandler(
        userMessage = uiState.userMessage,
        onShowMessage = onShowMessage,
        onDismiss = { viewModel.onEvent(DetailsEvent.ClearUserMessage) }
    )
    DetailsScreen(
        modifier = modifier,
        title = uiState.title,
        isLoading = uiState.isLoading,
        error = uiState.error,
        onRefresh = { viewModel.onEvent(DetailsEvent.Refresh) },
        onRetry = { viewModel.onEvent(DetailsEvent.Retry) },
        onOfflineModeClick = { viewModel.onEvent(DetailsEvent.ClearError) },
        onBackButtonClick = onBackButtonClick,
        onWishlistClick = {
            viewModel.onEvent(
                when (uiState.mediaType) {
                    is MediaType.Details.Movie -> DetailsEvent.WishlistMovie
                    is MediaType.Details.TvShow -> DetailsEvent.WishlistTvShow
                }
            )
        }
    )
}

@Suppress("LongParameterList")
@Composable
private fun DetailsScreen(
    title: TitleDetails?,
    isLoading: Boolean,
    error: Throwable?,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOfflineModeClick: () -> Unit,
    onBackButtonClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val windowWidth = currentWindowWidth()
    val hasBottomButton = windowWidth == WindowWidth.Compact && title != null && error == null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidrowTheme.colors.ground)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            MidrowContentOrError(
                error = error,
                onRetry = onRetry,
                onOfflineModeClick = onOfflineModeClick.takeIf { title != null }
            ) {
                MidrowSwipeRefresh(isRefreshing = isLoading, onRefresh = onRefresh) {
                    Crossfade(targetState = title == null, label = "details") { isSkeleton ->
                        if (isSkeleton || title == null) {
                            DetailsLayout(
                                windowWidth = windowWidth,
                                artwork = { shape -> ArtworkSkeleton(shape = shape) },
                                content = { TitleContentSkeleton() }
                            )
                        } else {
                            DetailsLayout(
                                windowWidth = windowWidth,
                                artwork = { shape ->
                                    TitleArtwork(
                                        modifier = Modifier.fillMaxSize(),
                                        artwork = title.artwork(windowWidth),
                                        shape = shape
                                    )
                                }
                            ) {
                                TitleContent(
                                    title = title,
                                    windowWidth = windowWidth,
                                    onWishlistClick = onWishlistClick
                                )
                            }
                        }
                    }
                }
            }
            StatusBarFade()
            MidrowBackButton(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 20.dp, top = 16.dp),
                onClick = onBackButtonClick,
                containerColor = MidrowTheme.colors.ground
            )
            MidrowSnackbarHost(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(
                        if (hasBottomButton) {
                            Modifier
                        } else {
                            Modifier
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(bottom = 12.dp)
                        }
                    ),
                snackbarHostState = LocalSnackbarHostState.current
            )
        }
        AnimatedVisibility(
            visible = hasBottomButton,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            WishlistButton(
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                        ).add(WindowInsets(bottom = 4.dp)).union(WindowInsets(bottom = 28.dp))
                    )
                    .padding(start = 20.dp, top = 12.dp, end = 20.dp)
                    .fillMaxWidth(),
                isWishlisted = title?.isWishlisted == true,
                onClick = onWishlistClick
            )
        }
    }
}

/** Keeps the clock readable over artwork of any color. */
@Composable
private fun StatusBarFade() {
    val ground = MidrowTheme.colors.ground
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ground.copy(alpha = 0.8f), ground.copy(alpha = 0f)))
            )
            .windowInsetsTopHeight(WindowInsets.statusBars.add(WindowInsets(top = 24.dp)))
    )
}

private fun TitleDetails.artwork(windowWidth: WindowWidth): Artwork? {
    val poster = posterPath?.let { Artwork(it, ArtworkSize.TallPoster) }
    val wide = wideArtwork(backdropPath, posterPath, ArtworkSize.LargeWide)
    return if (windowWidth == WindowWidth.Expanded) poster ?: wide else wide
}

@Composable
private fun DetailsLayout(
    windowWidth: WindowWidth,
    artwork: @Composable (Shape) -> Unit,
    content: @Composable () -> Unit
) {
    when (windowWidth) {
        WindowWidth.Expanded -> SideBySideLayout(artwork = artwork, content = content)

        WindowWidth.Medium -> SheetLayout(
            artworkHeight = 500,
            overlap = 52,
            sheetPadding = 32,
            sheetShape = RoundedCornerShape(topStart = 52.dp, topEnd = 52.dp),
            artwork = artwork,
            content = {
                Box(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                        )
                        .padding(horizontal = 8.dp)
                ) {
                    content()
                }
            }
        )

        WindowWidth.Compact -> SheetLayout(
            artworkHeight = 430,
            overlap = 48,
            sheetPadding = 28,
            sheetShape = MidrowTheme.shapes.sheet,
            artwork = artwork,
            content = content
        )
    }
}

@Composable
private fun SheetLayout(
    artworkHeight: Int,
    overlap: Int,
    sheetPadding: Int,
    sheetShape: Shape,
    artwork: @Composable (Shape) -> Unit,
    content: @Composable () -> Unit
) {
    val scrollState = rememberScrollState()
    val headerHeight =
        WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding() + BackButtonRowHeight
    val coveredAt = with(LocalDensity.current) {
        ((artworkHeight - overlap + sheetPadding).dp - headerHeight).roundToPx()
    }
    val isHeaderCovered by remember(coveredAt) {
        derivedStateOf { scrollState.value >= coveredAt }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Box(modifier = Modifier.height(artworkHeight.dp)) { artwork(RectangleShape) }
        Box(
            modifier = Modifier
                .padding(top = (artworkHeight - overlap).dp)
                .fillMaxWidth()
                .background(color = MidrowTheme.colors.ground, shape = sheetShape)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                )
                .padding(top = sheetPadding.dp, bottom = 28.dp)
        ) {
            content()
        }
    }
    AnimatedVisibility(visible = isHeaderCovered, enter = fadeIn(), exit = fadeOut()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(MidrowTheme.colors.ground)
        )
    }
}

@Composable
private fun SideBySideLayout(
    artwork: @Composable (Shape) -> Unit,
    content: @Composable () -> Unit
) {
    BoxWithConstraints {
        val artworkWidth = minOf(MaxArtworkWidth, maxWidth * MaxArtworkFraction)
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .width(artworkWidth)
                    .fillMaxHeight()
            ) {
                artwork(ArtworkSideShape)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Vertical + WindowInsetsSides.End
                        )
                    )
                    .padding(start = 20.dp, top = 40.dp, bottom = 28.dp)
            ) {
                content()
            }
        }
    }
}

private val BackButtonRowHeight = 72.dp
private val MaxArtworkWidth = 480.dp
private const val MaxArtworkFraction = 0.4f
private val ArtworkSideShape = RoundedCornerShape(topEnd = 56.dp, bottomEnd = 12.dp)
