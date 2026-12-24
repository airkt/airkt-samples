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

import com.android.build.gradle.internal.dsl.BaseAppModuleExtension
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import java.util.Properties

class ApiKeyProviderConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val apiKey = findApiKey()
        if (apiKey.isEmpty()) logger.warn("w: $MissingKeyMessage")

        extensions.configure<BaseAppModuleExtension> {
            defaultConfig.buildConfigField("String", "MIDROW_TMDB_API_KEY", "\"$apiKey\"")
        }

        failReleaseWithoutKey(isKeyMissing = apiKey.isEmpty())
    }

    private fun Project.findApiKey(): String {
        val localProperties = Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.isFile) {
            localPropertiesFile.inputStream().use(localProperties::load)
        }
        val apiKey = localProperties.getProperty("midrow.tmdb.apikey")
            ?: providers.environmentVariable("MIDROW_TMDB_API_KEY").orNull
        return apiKey.orEmpty().trim()
    }

    private fun Project.failReleaseWithoutKey(isKeyMissing: Boolean) {
        val checkReleaseApiKey = tasks.register("checkReleaseApiKey") {
            doLast {
                if (isKeyMissing) throw GradleException(MissingKeyMessage)
            }
        }
        // Unit tests of the release variant run neither task, so they still work without a key.
        tasks.configureEach {
            if (name == "minifyReleaseWithR8" || name == "packageRelease") {
                dependsOn(checkReleaseApiKey)
            }
        }
    }
}

private const val MissingKeyMessage =
    "The TMDB API key is missing. Set midrow.tmdb.apikey in local.properties " +
        "or the MIDROW_TMDB_API_KEY environment variable."
