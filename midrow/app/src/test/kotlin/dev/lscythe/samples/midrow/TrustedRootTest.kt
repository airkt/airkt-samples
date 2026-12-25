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

package dev.lscythe.samples.midrow

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.nulls.shouldNotBeNull
import okhttp3.OkHttpClient
import okio.ByteString.Companion.toByteString
import java.io.File

private const val PUBLISHED_FINGERPRINT = "96bcec06264976f37460779acf28c5a7cfe8a3c0aae11a8ffcee05c0bddf08c6"

class TrustedRootTest : FunSpec({
    val pem = File("src/main/res/raw/isrg_root_x1.pem").readText()

    fun OkHttpClient.trustedFingerprints() = x509TrustManager.shouldNotBeNull().acceptedIssuers
        .map { it.encoded.toByteString().sha256().hex() }

    test("the bundled root is trusted beside the roots of the phone") {
        val platformRoots = OkHttpClient().trustedFingerprints()

        val roots = OkHttpClient.Builder().trustRoot(pem).build().trustedFingerprints()

        roots shouldContain PUBLISHED_FINGERPRINT
        roots shouldContainAll platformRoots
    }
})
