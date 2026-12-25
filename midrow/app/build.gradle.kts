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

plugins {
    id("midrow.android.application")
    id("midrow.android.application.compose")
    id("midrow.android.lint")
    id("midrow.android.signingconfig")
    id("midrow.apikey.provider")
    id("midrow.kotest")

    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.aboutlibraries.android)
}

val appVersion = "1.0.1" // x-release-please-version

android {
    namespace = "dev.lscythe.samples.midrow"

    defaultConfig {
        applicationId = "dev.lscythe.samples.midrow"
        versionName = appVersion
        versionCode = appVersion.split(".").map(String::toInt).fold(0) { code, part ->
            require(part < 100) { "Each part of the version must stay below 100: $appVersion" }
            code * 100 + part
        }
    }

    buildFeatures.buildConfig = true

    buildTypes {
        debug {
            val isSampleData = providers.gradleProperty("midrow.sampleData").map(String::toBoolean)
            buildConfigField("boolean", "SAMPLE_DATA", isSampleData.getOrElse(false).toString())
        }
    }
}

// Tests read these files from disk, so Gradle must rerun them when the files change.
tasks.withType<Test>().configureEach {
    inputs.dir("src/debug/assets")
    inputs.dir("src/main/res/raw")
}

aboutLibraries {
    collect.configPath = file("aboutlibraries")
}

dependencies {
    implementation(project(":core:core-common"))
    implementation(project(":core:core-data"))
    implementation(project(":core:core-database"))
    implementation(project(":core:core-network"))
    implementation(project(":core:core-domain"))
    implementation(project(":core:core-model"))
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-designsystem"))
    implementation(project(":core:core-navigation"))

    implementation(project(":features:feature-home"))
    implementation(project(":features:feature-search"))
    implementation(project(":features:feature-wishlist"))
    implementation(project(":features:feature-settings"))
    implementation(project(":features:feature-list"))
    implementation(project(":features:feature-details"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.profileinstaller)

    implementation(libs.okhttp)
    implementation(libs.okhttp.tls)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.dagger.hilt.android)
    kapt(libs.dagger.hilt.compiler)
    implementation(libs.androidx.room.runtime)
}
