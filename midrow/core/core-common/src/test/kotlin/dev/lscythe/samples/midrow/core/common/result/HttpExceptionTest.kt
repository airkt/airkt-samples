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

package dev.lscythe.samples.midrow.core.common.result

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class HttpExceptionTest : FunSpec({
    test("leaves the query, and the API key in it, out of its text") {
        val exception = HttpException(
            statusCode = 404,
            statusMessage = "Not Found",
            url = "https://api.themoviedb.org/3/movie/1?api_key=secret"
        )

        exception.toString() shouldBe "404 Not Found https://api.themoviedb.org/3/movie/1 null"
    }
})
