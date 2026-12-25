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

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIcon
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIconButton
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val accent = MidrowTheme.colors.accent
    TextField(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (isFocused || query.isNotEmpty()) accent else Color.Transparent,
                shape = MidrowTheme.shapes.button
            ),
        value = query,
        onValueChange = onQueryChange,
        textStyle = MidrowTheme.typography.field,
        placeholder = {
            Text(
                text = stringResource(id = R.string.search_placeholder),
                style = MidrowTheme.typography.field
            )
        },
        leadingIcon = {
            MidrowIcon(
                modifier = Modifier
                    .padding(start = 18.dp, end = 12.dp)
                    .size(22.dp),
                iconResourceId = R.drawable.ic_search,
                contentDescription = null
            )
        },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                MidrowIconButton(
                    iconResourceId = R.drawable.ic_close,
                    contentDescription = stringResource(id = R.string.clear_search),
                    onClick = { onQueryChange("") },
                    containerColor = Color.Transparent
                )
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        singleLine = true,
        interactionSource = interactionSource,
        shape = MidrowTheme.shapes.button,
        colors = with(MidrowTheme.colors) {
            TextFieldDefaults.colors(
                focusedTextColor = text,
                unfocusedTextColor = text,
                cursorColor = accent,
                selectionColors = TextSelectionColors(
                    handleColor = accent,
                    backgroundColor = accent.copy(alpha = 0.4f)
                ),
                focusedContainerColor = surface,
                unfocusedContainerColor = surface,
                focusedLeadingIconColor = accent,
                unfocusedLeadingIconColor = accent,
                focusedPlaceholderColor = quietText,
                unfocusedPlaceholderColor = quietText,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        }
    )
}
