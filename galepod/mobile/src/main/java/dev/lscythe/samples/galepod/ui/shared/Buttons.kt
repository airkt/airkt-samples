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

package dev.lscythe.samples.galepod.ui.shared

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

private val FocusStroke = 3.dp

/** The keyboard focus ring, [gap] outside the element, or inside it when [gap] is negative. */
@Composable
fun Modifier.focusRing(shape: Shape, gap: Dp = 2.dp): Modifier {
    val color = GalepodTheme.colors.signalText
    var isFocused by remember { mutableStateOf(false) }
    return onFocusChanged { isFocused = it.isFocused }
        .drawWithContent {
            drawContent()
            if (isFocused) {
                val reach = (gap + FocusStroke / 2).toPx()
                val ringSize = Size(size.width + 2 * reach, size.height + 2 * reach)
                translate(-reach, -reach) {
                    drawOutline(
                        outline = shape.createOutline(ringSize, layoutDirection, this),
                        color = color,
                        style = Stroke(FocusStroke.toPx()),
                    )
                }
            }
        }
}

@Composable
fun Modifier.pressable(shape: Shape, fill: Color, onClick: () -> Unit, enabled: Boolean = true, role: Role = Role.Button): Modifier =
    focusRing(shape)
        .clip(shape)
        .background(fill)
        .clickable(enabled = enabled, role = role, onClick = onClick)

@Composable
fun RoundIconButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    fill: Color = Color.Transparent,
    tint: Color = GalepodTheme.colors.textQuiet,
    enabled: Boolean = true,
) {
    val colors = GalepodTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.62f)
            .pressable(CircleShape, if (enabled) fill else Color.Transparent, onClick, enabled)
            .then(if (enabled) Modifier else Modifier.border(1.5.dp, colors.line, CircleShape)),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = if (enabled) tint else colors.textQuietOnSky,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun SmallButton(text: String, color: Color, fill: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 44.dp)
            .pressable(CircleShape, fill, onClick)
            .padding(horizontal = 18.dp),
    ) {
        Text(text, style = GalepodType.pill, color = color, maxLines = 1)
    }
}

@Composable
fun FollowButton(podcastTitle: String, isFollowed: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    RoundIconButton(
        icon = if (isFollowed) R.drawable.ic_check else R.drawable.ic_add,
        label = stringResource(if (isFollowed) R.string.cd_unfollow_podcast else R.string.cd_follow_podcast, podcastTitle),
        onClick = onClick,
        iconSize = 20.dp,
        fill = if (isFollowed) colors.text else colors.fill,
        tint = if (isFollowed) colors.ground else colors.text,
        modifier = modifier,
    )
}

enum class MainButtonStyle { Signal, Quiet, Outlined }

@Composable
fun MainButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    style: MainButtonStyle = MainButtonStyle.Signal,
) {
    val colors = GalepodTheme.colors
    val contentColor = if (style == MainButtonStyle.Signal) colors.onSignal else colors.text
    val fill = when (style) {
        MainButtonStyle.Signal -> colors.signal
        MainButtonStyle.Quiet -> colors.fill
        MainButtonStyle.Outlined -> Color.Transparent
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressable(CircleShape, fill, onClick)
            .then(
                if (style == MainButtonStyle.Outlined) Modifier.border(2.dp, colors.text, CircleShape) else Modifier,
            )
            .padding(horizontal = 22.dp),
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
        }
        Text(text, style = GalepodType.button, color = contentColor, textAlign = TextAlign.Center)
    }
}

@Composable
fun TopicChip(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    val contentColor = if (isSelected) colors.ground else colors.text
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(44.dp)
            .pressable(CircleShape, if (isSelected) colors.text else Color.Transparent, onClick, role = Role.Tab)
            .then(if (isSelected) Modifier else Modifier.border(1.5.dp, colors.line, CircleShape))
            .semantics { selected = isSelected }
            .padding(horizontal = if (isSelected) 16.dp else 18.dp),
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp),
            )
        }
        Text(text, style = GalepodType.chip, color = contentColor, maxLines = 1)
    }
}

@Composable
fun PlayPill(state: EpisodeRowState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    val isActive = state.status == EpisodeRowStatus.Playing || state.status == EpisodeRowStatus.Loading
    val contentColor = if (isActive) colors.onSignal else colors.text
    val label = state.pillLabel()
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(44.dp)
            .pressable(CircleShape, if (isActive) colors.signal else colors.fill, onClick)
            .semantics { contentDescription = label }
            .padding(start = 13.dp, end = 16.dp),
    ) {
        if (state.status == EpisodeRowStatus.Loading) {
            Spinner(color = contentColor, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
        } else {
            Icon(
                painter = painterResource(if (isActive) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = state.pillText(),
            style = GalepodType.pill,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (state.status == EpisodeRowStatus.Played) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        if (state.playedFraction > 0f) {
            ThinSock(
                played = { state.playedFraction },
                restColor = colors.line,
                startHeight = 9.dp,
                modifier = Modifier.width(34.dp),
            )
        }
    }
}

@Composable
private fun EpisodeRowState.pillText(): String = when {
    status == EpisodeRowStatus.Played -> stringResource(R.string.episode_played)
    minutes == null -> stringResource(actionLabel)
    minutes == 0 -> stringResource(R.string.episode_less_than_minute_left)
    status == EpisodeRowStatus.NotStarted -> stringResource(R.string.episode_minutes, minutes)
    else -> stringResource(R.string.episode_minutes_left, minutes)
}

@Composable
private fun EpisodeRowState.pillLabel(): String {
    if (status == EpisodeRowStatus.Played) return stringResource(R.string.cd_play_again)
    val action = stringResource(actionLabel)
    val length = when {
        minutes == null -> return action
        minutes == 0 -> stringResource(R.string.cd_less_than_minute_left)
        status == EpisodeRowStatus.NotStarted -> pluralStringResource(R.plurals.cd_minutes, minutes, minutes)
        else -> pluralStringResource(R.plurals.cd_minutes_left, minutes, minutes)
    }
    return stringResource(R.string.cd_action_and_length, action, length)
}

private val EpisodeRowState.actionLabel: Int
    get() = if (status == EpisodeRowStatus.Playing || status == EpisodeRowStatus.Loading) {
        R.string.cd_pause
    } else {
        R.string.cd_play
    }
