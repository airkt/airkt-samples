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

package dev.lscythe.samples.midrow.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIconButton
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MidrowTheme.colors.white
) {
    MidrowIconButton(
        modifier = modifier
            .size(MidrowBackButtonShapeSize)
            .background(
                color = MidrowTheme.colors.primarySoft,
                shape = MidrowTheme.shapes.smallMedium
            ),
        iconResourceId = R.drawable.ic_arrow_back,
        contentDescription = stringResource(id = R.string.back),
        onClick = onClick,
        tint = tint
    )
}

private val MidrowBackButtonShapeSize = 32.dp
