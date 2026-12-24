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

package dev.lscythe.samples.midrow.feature.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIcon
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.R

@Composable
internal fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconResourceId: Int? = null,
    detail: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier.semantics(mergeDescendants = true) {}
                }
            )
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconResourceId != null) {
            MidrowIcon(
                modifier = Modifier.size(22.dp),
                iconResourceId = iconResourceId,
                contentDescription = null,
                tint = MidrowTheme.colors.accent
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = MidrowTheme.typography.label)
            if (detail != null) {
                Text(
                    text = detail,
                    color = MidrowTheme.colors.quietText,
                    style = MidrowTheme.typography.small
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                color = MidrowTheme.colors.quietText,
                style = MidrowTheme.typography.summary
            )
        }
        if (onClick != null) {
            MidrowIcon(
                modifier = Modifier.size(20.dp),
                iconResourceId = R.drawable.ic_arrow_forward,
                contentDescription = null,
                tint = MidrowTheme.colors.quietText
            )
        }
    }
}
