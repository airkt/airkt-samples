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

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import dev.lscythe.samples.galepod.BuildConfig
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.player.formatString
import java.time.Duration

private const val PRIVACY_POLICY_URL = "https://policies.lscythe.dev/galepod/"

@Composable
fun AppSettingsBottomSheet(
    subscribedCount: Int,
    queueCount: Int,
    sleepTimerRemaining: Duration?,
    onDismissRequest: () -> Unit,
    onRefreshFeeds: () -> Unit,
    onOpenQueue: () -> Unit,
    onClearQueue: () -> Unit,
    skipSilenceEnabled: Boolean = false,
    onToggleSkipSilence: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var showLicensesDialog by rememberSaveable { mutableStateOf(false) }
    var showLibraries by rememberSaveable { mutableStateOf(false) }

    GalepodSheet(onDismissRequest) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            AppHeader()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = if (isLargeText()) 2 else 3,
            ) {
                StatTile(subscribedCount.toString(), stringResource(R.string.profile_followed_label), Modifier.weight(1f))
                StatTile(queueCount.toString(), stringResource(R.string.profile_queue_label), Modifier.weight(1f))
                StatTile(
                    value = sleepTimerRemaining?.takeIf { it > Duration.ZERO }?.formatString()
                        ?: stringResource(R.string.sleep_timer_off),
                    label = stringResource(R.string.profile_sleep_label),
                    modifier = Modifier.weight(1f),
                )
            }
            Column {
                SkipSilenceRow(skipSilenceEnabled, onToggleSkipSilence)
                SettingsRow(R.drawable.ic_refresh, stringResource(R.string.refresh_feeds)) {
                    onRefreshFeeds()
                    onDismissRequest()
                }
                SettingsRow(R.drawable.ic_queue_music, stringResource(R.string.queue_title, queueCount)) {
                    onDismissRequest()
                    onOpenQueue()
                }
                if (queueCount > 0) {
                    SettingsRow(R.drawable.ic_delete, stringResource(R.string.clear_queue)) {
                        onClearQueue()
                        onDismissRequest()
                    }
                }
                SettingsRow(R.drawable.ic_privacy, stringResource(R.string.privacy_policy)) {
                    context.openPrivacyPolicy()
                }
                SettingsRow(R.drawable.ic_document, stringResource(R.string.open_source_licenses)) {
                    showLicensesDialog = true
                }
            }
            Text(
                text = stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
                style = GalepodType.caption,
                color = GalepodTheme.colors.textQuiet,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (showLicensesDialog) {
        LicensesDialog(
            onDismissRequest = { showLicensesDialog = false },
            onOpenLibraries = {
                showLicensesDialog = false
                showLibraries = true
            },
        )
    }
    if (showLibraries) {
        LibrariesSheet(onDismissRequest = { showLibraries = false })
    }
}

private fun Context.openPrivacyPolicy() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, getString(R.string.no_browser, PRIVACY_POLICY_URL), Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun AppHeader() {
    val colors = GalepodTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_logo),
            contentDescription = null,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(17.dp)),
        )
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = GalepodType.appName,
                color = colors.text,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(R.string.profile_subtitle), style = GalepodType.settingsDetail, color = colors.textQuiet)
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(colors.fill, RoundedCornerShape(18.dp))
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Text(value, style = GalepodType.tileNumber, color = colors.text, maxLines = 1)
        Text(label, style = GalepodType.caption, color = colors.text, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingsRow(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    val color = GalepodTheme.colors.text
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .pressable(RoundedCornerShape(12.dp), Color.Transparent, onClick)
            .padding(vertical = 6.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(label, style = GalepodType.settingsRow, color = color)
    }
}
