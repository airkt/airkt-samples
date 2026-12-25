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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.core.ui.mapper.asUserMessage

/** Fades between the two sides. Each side keeps its scroll position while the other one shows. */
@Composable
fun MidrowMediaSides(
    selected: MediaTab,
    modifier: Modifier = Modifier,
    content: @Composable (MediaTab) -> Unit
) {
    val sides = rememberSaveableStateHolder()
    Crossfade(modifier = modifier, targetState = selected, label = "side") { side ->
        sides.SaveableStateProvider(key = side) { content(side) }
    }
}

/** Shows [content], or [errorHeader] and the full error view while there is an [error]. */
@Composable
fun MidrowContentOrError(
    error: Throwable?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onOfflineModeClick: (() -> Unit)? = null,
    errorHeader: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    AnimatedContent(
        modifier = modifier,
        targetState = error,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentKey = { it == null },
        label = "error"
    ) { shownError ->
        if (shownError == null) {
            content()
        } else {
            Column {
                errorHeader()
                MidrowErrorView(
                    modifier = Modifier.fillMaxSize(),
                    message = shownError.asUserMessage(),
                    onRetry = onRetry,
                    onOfflineModeClick = onOfflineModeClick
                )
            }
        }
    }
}
