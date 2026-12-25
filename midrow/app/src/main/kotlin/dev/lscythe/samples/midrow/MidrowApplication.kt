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

package dev.lscythe.samples.midrow

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import javax.inject.Inject

@HiltAndroidApp
class MidrowApplication : Application(), ImageLoaderFactory {
    @Inject
    lateinit var interceptors: Set<@JvmSuppressWildcards Interceptor>

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient {
            OkHttpClient.Builder()
                .apply { interceptors.forEach(::addInterceptor) }
                .apply { if (isPictureServerUntrusted) trustRoot(pictureServerRoot()) }
                .build()
        }
        .build()

    // image.tmdb.org is signed by Let's Encrypt, whose root Android ships only from 7.1.1.
    private val isPictureServerUntrusted = Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1

    private fun pictureServerRoot(): String =
        resources.openRawResource(R.raw.isrg_root_x1).bufferedReader().use { it.readText() }
}
