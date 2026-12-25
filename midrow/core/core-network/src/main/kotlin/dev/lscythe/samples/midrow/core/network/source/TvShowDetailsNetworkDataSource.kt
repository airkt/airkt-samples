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

package dev.lscythe.samples.midrow.core.network.source

import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.common.result.isFailure
import dev.lscythe.samples.midrow.core.common.result.isNotFound
import dev.lscythe.samples.midrow.core.common.result.isSuccess
import dev.lscythe.samples.midrow.core.network.api.service.TvShowService
import dev.lscythe.samples.midrow.core.network.model.tvshow.NetworkTvShowDetails
import dev.lscythe.samples.midrow.core.network.util.Constants
import dev.lscythe.samples.midrow.core.network.util.MESSAGE_UNHANDLED_STATE
import javax.inject.Inject

class TvShowDetailsNetworkDataSource @Inject constructor(private val tvShowService: TvShowService) {
    suspend fun getById(
        id: Int,
        appendToResponse: String = Constants.Fields.DETAILS_APPEND_TO_RESPONSE
    ): MidrowResult<NetworkTvShowDetails> = tvShowService.getDetailsById(id, appendToResponse)

    suspend fun getByIds(
        ids: List<Int>,
        appendToResponse: String = Constants.Fields.DETAILS_APPEND_TO_RESPONSE
    ): MidrowResult<List<NetworkTvShowDetails>> {
        val tvShows = ids.mapNotNull { id ->
            val response = tvShowService.getDetailsById(id, appendToResponse)

            when {
                response.isSuccess() -> response.value
                response.isNotFound() -> null
                response.isFailure() -> return MidrowResult.failure(response.error)
                else -> error("$MESSAGE_UNHANDLED_STATE $response")
            }
        }

        return MidrowResult.success(tvShows)
    }
}
