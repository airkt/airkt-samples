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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

/** The closed search field. It only opens the search page, where [SearchField] takes the text. */
@Composable
fun SearchFieldButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressable(RoundedCornerShape(26.dp), colors.card, onClick)
            .padding(horizontal = 18.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            tint = colors.text,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = stringResource(R.string.search_for_a_podcast),
            style = GalepodType.searchField,
            color = colors.textQuiet,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SearchField(state: TextFieldState, onBack: () -> Unit, modifier: Modifier = Modifier, fieldModifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    val keyboard = LocalSoftwareKeyboardController.current
    val shape = RoundedCornerShape(28.dp)
    val hint = stringResource(R.string.search_for_a_podcast)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(colors.card, shape)
            .border(2.dp, colors.signal, shape)
            .padding(horizontal = 4.dp),
    ) {
        RoundIconButton(
            icon = R.drawable.ic_arrow_back,
            label = stringResource(R.string.cd_back),
            onClick = onBack,
            size = 48.dp,
            tint = colors.text,
        )
        BasicTextField(
            state = state,
            textStyle = GalepodType.searchField.copy(color = colors.text),
            cursorBrush = SolidColor(colors.signal),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { keyboard?.hide() },
            decorator = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.text.isEmpty()) {
                        Text(hint, style = GalepodType.searchField, color = colors.textQuiet, maxLines = 1)
                    }
                    innerTextField()
                }
            },
            modifier = fieldModifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .semantics { contentDescription = hint },
        )
        if (state.text.isNotEmpty()) {
            RoundIconButton(
                icon = R.drawable.ic_close,
                label = stringResource(R.string.cd_clear_search),
                onClick = { state.clearText() },
                size = 48.dp,
            )
        }
    }
}
