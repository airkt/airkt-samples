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

package dev.lscythe.samples.midrow.core.domain.repository

import androidx.paging.PagingData
import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.domain.model.MediaTypeModel
import dev.lscythe.samples.midrow.core.domain.model.TvShowModel
import kotlinx.coroutines.flow.Flow

interface TvShowRepository {
    fun getByMediaType(mediaTypeModel: MediaTypeModel.TvShow): Flow<MidrowResult<List<TvShowModel>>>
    fun getPagingByMediaType(mediaTypeModel: MediaTypeModel.TvShow): Flow<PagingData<TvShowModel>>
    fun search(query: String): Flow<PagingData<TvShowModel>>
}
