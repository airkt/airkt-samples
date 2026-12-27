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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

@Composable
fun SkipSilenceRow(isOn: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .focusRing(shape)
            .clip(shape)
            .toggleable(value = isOn, role = Role.Switch, onValueChange = onToggle)
            .padding(vertical = 6.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_skip_silence),
            contentDescription = null,
            tint = colors.text,
            modifier = Modifier.size(22.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.skip_silence), style = GalepodType.settingsRow, color = colors.text)
            Text(stringResource(R.string.skip_silence_subtitle), style = GalepodType.settingsDetail, color = colors.textQuiet)
        }
        SwitchPicture(isOn)
    }
}

@Composable
private fun SwitchPicture(isOn: Boolean) {
    val colors = GalepodTheme.colors
    Box(
        contentAlignment = if (isOn) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier
            .size(width = 54.dp, height = 32.dp)
            .then(
                if (isOn) {
                    Modifier.background(colors.signal, CircleShape)
                } else {
                    Modifier.border(2.dp, colors.line, CircleShape)
                },
            )
            .padding(horizontal = if (isOn) 5.dp else 7.dp),
    ) {
        Box(
            Modifier
                .size(if (isOn) 22.dp else 18.dp)
                .background(if (isOn) colors.onSignal else colors.line, CircleShape),
        )
    }
}
