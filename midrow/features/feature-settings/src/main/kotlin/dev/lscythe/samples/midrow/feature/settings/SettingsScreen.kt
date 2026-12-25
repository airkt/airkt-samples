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

package dev.lscythe.samples.midrow.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.MidrowSectionHeader
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.core.ui.screenContentPadding
import dev.lscythe.samples.midrow.core.ui.screenTopPadding

@Composable
internal fun SettingsRoute(
    onLicencesClick: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val resources = LocalResources.current
    val uriHandler = LocalUriHandler.current
    val openLink = { url: String ->
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            onShowMessage(resources.getString(R.string.no_app_for_link, url))
        }
    }
    SettingsScreen(
        modifier = modifier,
        version = viewModel.version,
        onSourceCodeClick = { openLink(viewModel.repoUrl) },
        onPrivacyPolicyClick = { openLink(viewModel.privacyPolicyUrl) },
        onLicencesClick = onLicencesClick
    )
}

@Composable
private fun SettingsScreen(
    version: String,
    onSourceCodeClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onLicencesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val about = @Composable { aboutModifier: Modifier ->
        AboutSection(
            modifier = aboutModifier,
            version = version,
            onSourceCodeClick = onSourceCodeClick,
            onPrivacyPolicyClick = onPrivacyPolicyClick,
            onLicencesClick = onLicencesClick
        )
    }
    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(screenContentPadding(top = screenTopPadding())),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        MidrowScreenHeader(titleResourceId = R.string.settings)
        if (currentWindowWidth() == WindowWidth.Expanded) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppCard(modifier = Modifier.width(440.dp))
                about(
                    Modifier
                        .weight(1f)
                        .offset(y = (-8).dp)
                )
            }
        } else {
            AppCard()
            about(Modifier)
        }
    }
}

@Composable
private fun AppCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(color = MidrowTheme.colors.surface, shape = MidrowTheme.shapes.appCard)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon()
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(id = R.string.midrow),
                    style = MidrowTheme.typography.brand
                )
                Text(
                    text = stringResource(id = R.string.tagline),
                    color = MidrowTheme.colors.quietText,
                    style = MidrowTheme.typography.tagline
                )
            }
        }
        HorizontalDivider(thickness = 2.dp, color = MidrowTheme.colors.divider)
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier.size(width = 76.dp, height = 48.dp),
                painter = painterResource(id = R.drawable.logo_tmdb),
                contentDescription = null
            )
            Text(
                text = stringResource(id = R.string.tmdb_attribution),
                style = MidrowTheme.typography.small
            )
        }
    }
}

@Composable
private fun AppIcon() {
    Image(
        modifier = Modifier
            .size(84.dp)
            .clip(MidrowTheme.shapes.appIcon),
        painter = painterResource(id = R.drawable.ic_app_art),
        contentDescription = null
    )
}

@Composable
private fun AboutSection(
    version: String,
    onSourceCodeClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onLicencesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MidrowSectionHeader(titleResourceId = R.string.about)
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clip(MidrowTheme.shapes.button)
                .background(MidrowTheme.colors.surface)
                .padding(vertical = 6.dp)
        ) {
            SettingsRow(
                iconResourceId = R.drawable.ic_code,
                title = stringResource(id = R.string.source_code),
                onClick = onSourceCodeClick
            )
            SettingsRow(
                iconResourceId = R.drawable.ic_shield,
                title = stringResource(id = R.string.privacy_policy),
                onClick = onPrivacyPolicyClick
            )
            SettingsRow(
                iconResourceId = R.drawable.ic_document,
                title = stringResource(id = R.string.open_source_licences),
                detail = stringResource(id = R.string.built_on_cinemax),
                onClick = onLicencesClick
            )
            SettingsRow(
                iconResourceId = R.drawable.ic_info,
                title = stringResource(id = R.string.version),
                value = version
            )
        }
    }
}
