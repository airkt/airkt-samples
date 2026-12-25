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

package dev.lscythe.samples.midrow.core.common.result

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

@OptIn(ExperimentalContracts::class)
fun <T> MidrowResult<T>.isLoading(): Boolean {
    contract {
        returns() implies (this@isLoading is MidrowResult.Loading<T>)
    }
    return this is MidrowResult.Loading<T>
}

@OptIn(ExperimentalContracts::class)
fun <T> MidrowResult<T>.isSuccess(): Boolean {
    contract {
        returns() implies (this@isSuccess is MidrowResult.Success<T>)
    }
    return this is MidrowResult.Success<T>
}

@OptIn(ExperimentalContracts::class)
fun <T> MidrowResult<T>.isFailure(): Boolean {
    contract {
        returns() implies (this@isFailure is MidrowResult.Failure<T>)
    }
    return this is MidrowResult.Failure<T>
}

fun MidrowResult<*>.isNotFound(): Boolean =
    this is MidrowResult.Failure.HttpError && statusCode == HTTP_NOT_FOUND

private const val HTTP_NOT_FOUND = 404
