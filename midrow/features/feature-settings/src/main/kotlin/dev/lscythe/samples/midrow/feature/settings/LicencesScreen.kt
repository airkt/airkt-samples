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

import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.screenTopPadding

@Composable
internal fun LicencesRoute(
    @RawRes librariesResourceId: Int,
    onBackButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val libraries by produceState(emptyList<Library>(), context, librariesResourceId) {
        value = context.readLibraries(librariesResourceId)
    }
    var openedLibraryId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        MidrowScreenHeader(
            modifier = Modifier.padding(top = screenTopPadding()),
            titleResourceId = R.string.open_source_licences,
            style = MidrowTheme.typography.screenTitle,
            onBackClick = onBackButtonClick
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            itemsIndexed(items = libraries, key = { _, library -> library.uniqueId }) { index, library ->
                SettingsRow(
                    modifier = Modifier
                        .clip(cardSliceShape(isFirst = index == 0, isLast = index == libraries.lastIndex))
                        .background(MidrowTheme.colors.surface),
                    title = library.name,
                    detail = library.detail,
                    onClick = { openedLibraryId = library.uniqueId }
                )
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing)) }
        }
    }

    libraries.firstOrNull { it.uniqueId == openedLibraryId }?.let { library ->
        LicenceSheet(library = library, onDismiss = { openedLibraryId = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LicenceSheet(library: Library, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidrowTheme.colors.surface,
        contentColor = MidrowTheme.colors.text
    ) {
        SelectionContainer {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = library.name, style = MidrowTheme.typography.sectionTitle)
                Text(
                    text = library.detail,
                    color = MidrowTheme.colors.quietText,
                    style = MidrowTheme.typography.small
                )
                library.licenses.forEach { licence ->
                    Text(
                        text = licence.licenseContent ?: licence.url.orEmpty(),
                        style = MidrowTheme.typography.small
                    )
                }
            }
        }
    }
}

@Composable
private fun cardSliceShape(isFirst: Boolean, isLast: Boolean) = with(MidrowTheme.shapes.button) {
    val square = CornerSize(0.dp)
    copy(
        topStart = if (isFirst) topStart else square,
        topEnd = if (isFirst) topEnd else square,
        bottomEnd = if (isLast) bottomEnd else square,
        bottomStart = if (isLast) bottomStart else square
    )
}

internal val Library.detail: String
    get() {
        val licenceNames = licenses.joinToString(transform = License::name)
        val copyright = description?.takeIf { it.startsWith(prefix = "Copyright") }
        return if (copyright != null) {
            "$copyright\n$licenceNames"
        } else {
            listOfNotNull(artifactVersion?.ifEmpty { null }, licenceNames).joinToString()
        }
    }
