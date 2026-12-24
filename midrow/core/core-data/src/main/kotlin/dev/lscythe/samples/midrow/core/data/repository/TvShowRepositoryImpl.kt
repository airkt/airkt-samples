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

package dev.lscythe.samples.midrow.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingData
import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.data.mapper.asMediaType
import dev.lscythe.samples.midrow.core.data.mapper.asNetworkMediaType
import dev.lscythe.samples.midrow.core.data.mapper.asTvShowEntity
import dev.lscythe.samples.midrow.core.data.mapper.asTvShowModel
import dev.lscythe.samples.midrow.core.data.mapper.listMap
import dev.lscythe.samples.midrow.core.data.mapper.pagingMap
import dev.lscythe.samples.midrow.core.data.paging.SearchTvShowPagingSource
import dev.lscythe.samples.midrow.core.data.paging.TvShowRemoteMediator
import dev.lscythe.samples.midrow.core.data.util.defaultPagingConfig
import dev.lscythe.samples.midrow.core.database.model.tvshow.TvShowEntity
import dev.lscythe.samples.midrow.core.database.source.TvShowDatabaseDataSource
import dev.lscythe.samples.midrow.core.domain.model.MediaTypeModel
import dev.lscythe.samples.midrow.core.domain.model.TvShowModel
import dev.lscythe.samples.midrow.core.domain.repository.TvShowRepository
import dev.lscythe.samples.midrow.core.network.common.networkBoundResource
import dev.lscythe.samples.midrow.core.network.source.TvShowNetworkDataSource
import dev.lscythe.samples.midrow.core.network.util.PAGE_SIZE
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TvShowRepositoryImpl @Inject constructor(
    private val databaseDataSource: TvShowDatabaseDataSource,
    private val networkDataSource: TvShowNetworkDataSource
) : TvShowRepository {
    override fun getByMediaType(
        mediaTypeModel: MediaTypeModel.TvShow
    ): Flow<MidrowResult<List<TvShowModel>>> {
        val mediaType = mediaTypeModel.asMediaType()
        return networkBoundResource(
            query = {
                databaseDataSource.getByMediaType(
                    mediaType = mediaType,
                    pageSize = PAGE_SIZE
                ).listMap(TvShowEntity::asTvShowModel)
            },
            fetch = { networkDataSource.getByMediaType(mediaType.asNetworkMediaType()) },
            saveFetchResult = { response ->
                databaseDataSource.deleteByMediaTypeAndInsertAll(
                    mediaType = mediaType,
                    tvShows = response.results.map { it.asTvShowEntity(mediaType) }
                )
            }
        )
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagingByMediaType(
        mediaTypeModel: MediaTypeModel.TvShow
    ): Flow<PagingData<TvShowModel>> {
        val mediaType = mediaTypeModel.asMediaType()
        return Pager(
            config = defaultPagingConfig,
            remoteMediator = TvShowRemoteMediator(databaseDataSource, networkDataSource, mediaType),
            pagingSourceFactory = { databaseDataSource.getPagingByMediaType(mediaType) }
        ).flow.pagingMap(TvShowEntity::asTvShowModel)
    }

    override fun search(query: String): Flow<PagingData<TvShowModel>> = Pager(
        config = defaultPagingConfig,
        pagingSourceFactory = { SearchTvShowPagingSource(query, networkDataSource) }
    ).flow
}
