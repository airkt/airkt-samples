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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowButton
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPlaceholder
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.UserMessage
import dev.lscythe.samples.midrow.core.ui.mapper.asString

@Composable
fun MidrowMessageView(
    @DrawableRes sceneResourceId: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    buttons: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(screenBottomInsets())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            modifier = Modifier.size(width = 300.dp, height = 190.dp),
            painter = painterResource(id = sceneResourceId),
            contentDescription = null
        )
        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                text = title,
                textAlign = TextAlign.Center,
                style = MidrowTheme.typography.messageTitle
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = body,
                color = MidrowTheme.colors.quietText,
                textAlign = TextAlign.Center,
                style = MidrowTheme.typography.message.copy(lineBreak = LineBreak.Heading)
            )
        }
        Column(
            modifier = Modifier.widthIn(max = 350.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = buttons
        )
    }
}

/** Pass [onOfflineModeClick] only when there is cached content to show. */
@Composable
fun MidrowErrorView(
    message: UserMessage,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onOfflineModeClick: (() -> Unit)? = null
) {
    val isOffline = message.messageResourceId == R.string.no_internet_connection
    MidrowMessageView(
        modifier = modifier,
        sceneResourceId = R.drawable.scene_unlit_row,
        title = stringResource(id = if (isOffline) R.string.offline_title else R.string.error_title),
        body = stringResource(
            id = when {
                !isOffline -> R.string.error_hint
                onOfflineModeClick == null -> R.string.offline_hint_nothing_cached
                else -> R.string.offline_hint
            }
        )
    ) {
        MidrowButton(
            modifier = Modifier.fillMaxWidth(),
            textResourceId = R.string.try_again,
            onClick = onRetry
        )
        if (onOfflineModeClick != null) {
            MidrowButton(
                modifier = Modifier.fillMaxWidth(),
                textResourceId = R.string.offline_mode,
                onClick = onOfflineModeClick,
                quiet = true
            )
        }
    }
}

@Composable
fun MidrowErrorCard(message: UserMessage, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = MidrowTheme.colors.surface, shape = MidrowTheme.shapes.errorCard)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = message.asString(),
            color = MidrowTheme.colors.error,
            style = MidrowTheme.typography.label
        )
        MidrowButton(
            modifier = Modifier.fillMaxWidth(),
            textResourceId = R.string.try_again,
            onClick = onRetry,
            quiet = true
        )
    }
}

@Composable
fun MidrowSectionHeaderSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .size(width = 190.dp, height = 24.dp)
            .midrowPlaceholder(color = MidrowTheme.colors.raised, shape = MidrowTheme.shapes.line)
    )
}

@Composable
fun MidrowPosterRailSkeleton(modifier: Modifier = Modifier, posterSize: DpSize = posterCardSize()) {
    MidrowPosterRail(modifier = modifier, items = SkeletonCards) {
        Box(
            modifier = Modifier
                .size(posterSize)
                .midrowPlaceholder(
                    color = MidrowTheme.colors.surface,
                    shape = MidrowTheme.shapes.art
                )
        )
    }
}

@Composable
fun MidrowUpcomingRailSkeleton(modifier: Modifier = Modifier) {
    MidrowRail(modifier = modifier, items = SkeletonCards) {
        Box(
            modifier = Modifier
                .size(width = UpcomingCardWidth, height = UpcomingCardHeight)
                .midrowPlaceholder(
                    color = MidrowTheme.colors.surface,
                    shape = MidrowTheme.shapes.upcomingCard
                )
        )
    }
}

@Composable
fun MidrowRankedRowSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(rankedPosterSize().height)
            .midrowPlaceholder(color = MidrowTheme.colors.surface, shape = MidrowTheme.shapes.art)
    )
}

@Composable
fun MidrowListRowSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = ListPosterWidth, height = ListPosterHeight)
                .midrowPlaceholder(
                    color = MidrowTheme.colors.surface,
                    shape = MidrowTheme.shapes.art
                )
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MidrowLineSkeleton(widthFraction = 0.7f, height = 20.dp, isTitle = true)
            MidrowLineSkeleton(widthFraction = 0.5f)
            MidrowLineSkeleton(widthFraction = 1f)
            MidrowLineSkeleton(widthFraction = 0.82f)
        }
    }
}

@Composable
fun MidrowLineSkeleton(
    widthFraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    isTitle: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .midrowPlaceholder(
                color = if (isTitle) MidrowTheme.colors.raised else MidrowTheme.colors.surface,
                shape = MidrowTheme.shapes.line
            )
    )
}

private val SkeletonCards = List(6) { it }
