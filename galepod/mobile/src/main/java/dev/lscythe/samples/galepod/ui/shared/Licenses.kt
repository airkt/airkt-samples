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

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LicensesDialog(onDismissRequest: () -> Unit, onOpenLibraries: () -> Unit) {
    val colors = GalepodTheme.colors
    Dialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 326.dp)
                .background(colors.menu, RoundedCornerShape(28.dp))
                .padding(24.dp),
        ) {
            SheetTitle(stringResource(R.string.open_source_licenses))
            Text(
                text = stringResource(R.string.open_source_licenses_body),
                style = GalepodType.stateText,
                color = colors.text,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MainButton(stringResource(R.string.all_libraries), onOpenLibraries, style = MainButtonStyle.Quiet)
                MainButton(stringResource(R.string.ok), onDismissRequest)
            }
        }
    }
}

@Composable
fun LibrariesSheet(onDismissRequest: () -> Unit) {
    val context = LocalContext.current
    val libraries by produceState(emptyList<Library>(), context) { value = context.readLibraries() }
    var openedLibraryId by rememberSaveable { mutableStateOf<String?>(null) }

    GalepodSheet(onDismissRequest) {
        SheetTitle(stringResource(R.string.all_libraries))
        LazyColumn(Modifier.weight(1f, fill = false)) {
            items(libraries, key = Library::uniqueId) { library ->
                val isOpen = library.uniqueId == openedLibraryId
                LibraryRow(library, isOpen, onToggle = { openedLibraryId = library.uniqueId.takeUnless { isOpen } })
            }
        }
    }
}

@Composable
private fun LibraryRow(library: Library, isOpen: Boolean, onToggle: () -> Unit) {
    val colors = GalepodTheme.colors
    Column {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .pressable(RoundedCornerShape(12.dp), Color.Transparent, onToggle)
                .semantics {
                    if (isOpen) {
                        collapse {
                            onToggle()
                            true
                        }
                    } else {
                        expand {
                            onToggle()
                            true
                        }
                    }
                }
                .padding(vertical = 6.dp),
        ) {
            Text(library.name, style = GalepodType.settingsRow, color = colors.text)
            Text(library.detail, style = GalepodType.settingsDetail, color = colors.textQuiet)
        }
        if (isOpen) {
            library.licenses.forEach { license ->
                Text(
                    text = license.licenseContent ?: license.url.orEmpty(),
                    style = GalepodType.settingsDetail,
                    color = colors.text,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

private suspend fun Context.readLibraries(): List<Library> = withContext(Dispatchers.IO) {
    val json = resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use { it.readText() }
    Libs.Builder().withJson(json).build().libraries.inReadingOrder()
}

internal fun List<Library>.inReadingOrder(): List<Library> = sortedWith(
    compareBy<Library> { ShownFirst.indexOf(it.uniqueId).takeIf { index -> index >= 0 } ?: ShownFirst.size }
        .thenBy(String.CASE_INSENSITIVE_ORDER, Library::name),
)

internal val Library.detail: String
    get() {
        val licenseNames = licenses.joinToString(transform = License::name)
        val copyright = description?.takeIf { it.startsWith("Copyright") }
        return if (copyright != null) {
            "$copyright\n$licenseNames"
        } else {
            listOfNotNull(artifactVersion?.ifEmpty { null }, licenseNames).joinToString()
        }
    }

private val ShownFirst = listOf("com.example.jetcaster:jetcaster", "font:archivo")
