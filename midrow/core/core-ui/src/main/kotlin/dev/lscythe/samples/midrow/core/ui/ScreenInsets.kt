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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalBottomBarInsets = staticCompositionLocalOf { WindowInsets(0) }

/** For the pages that open over the tabs, where the bottom bar is gone. */
@Composable
fun WithoutBottomBar(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBottomBarInsets provides WindowInsets(0), content = content)
}

/** Covers the bottom bar, the gesture bar or the keyboard, whichever is tallest. */
@Composable
fun screenBottomInsets(): WindowInsets =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).union(LocalBottomBarInsets.current)

/** Lets a list scroll behind the bars and still end clear of them. */
@Composable
fun screenContentPadding(top: Dp, horizontal: Dp = 0.dp): PaddingValues = screenBottomInsets()
    .add(WindowInsets(left = horizontal, top = top, right = horizontal, bottom = 24.dp))
    .asPaddingValues()
