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

package dev.lscythe.samples.midrow.feature.settings.navigation

import androidx.annotation.RawRes
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.lscythe.samples.midrow.core.navigation.MidrowNavigationDestination
import dev.lscythe.samples.midrow.feature.settings.LicencesRoute
import dev.lscythe.samples.midrow.feature.settings.SettingsRoute

object SettingsDestination : MidrowNavigationDestination {
    override val route = "settings_route"
    override val destination = "settings_destination"
}

object LicencesDestination : MidrowNavigationDestination {
    override val route = "licences_route"
    override val destination = "licences_destination"
}

fun NavGraphBuilder.settingsGraph(
    onNavigateToLicencesDestination: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) = composable(route = SettingsDestination.route) {
    SettingsRoute(
        modifier = modifier,
        onLicencesClick = onNavigateToLicencesDestination,
        onShowMessage = onShowMessage
    )
}

fun NavGraphBuilder.licencesGraph(
    @RawRes librariesResourceId: Int,
    onBackButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) = composable(route = LicencesDestination.route) {
    LicencesRoute(
        modifier = modifier,
        librariesResourceId = librariesResourceId,
        onBackButtonClick = onBackButtonClick
    )
}
