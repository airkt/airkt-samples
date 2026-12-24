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
import dev.lscythe.samples.midrow.core.data.mapper.asMovieEntity
import dev.lscythe.samples.midrow.core.data.mapper.asMovieModel
import dev.lscythe.samples.midrow.core.data.mapper.asNetworkMediaType
import dev.lscythe.samples.midrow.core.data.mapper.listMap
import dev.lscythe.samples.midrow.core.data.mapper.pagingMap
import dev.lscythe.samples.midrow.core.data.paging.MovieRemoteMediator
import dev.lscythe.samples.midrow.core.data.paging.SearchMoviePagingSource
import dev.lscythe.samples.midrow.core.data.util.defaultPagingConfig
import dev.lscythe.samples.midrow.core.database.model.movie.MovieEntity
import dev.lscythe.samples.midrow.core.database.source.MovieDatabaseDataSource
import dev.lscythe.samples.midrow.core.domain.model.MediaTypeModel
import dev.lscythe.samples.midrow.core.domain.model.MovieModel
import dev.lscythe.samples.midrow.core.domain.repository.MovieRepository
import dev.lscythe.samples.midrow.core.network.common.networkBoundResource
import dev.lscythe.samples.midrow.core.network.source.MovieNetworkDataSource
import dev.lscythe.samples.midrow.core.network.util.PAGE_SIZE
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val databaseDataSource: MovieDatabaseDataSource,
    private val networkDataSource: MovieNetworkDataSource
) : MovieRepository {
    override fun getByMediaType(
        mediaTypeModel: MediaTypeModel.Movie
    ): Flow<MidrowResult<List<MovieModel>>> {
        val mediaType = mediaTypeModel.asMediaType()
        return networkBoundResource(
            query = {
                databaseDataSource.getByMediaType(
                    mediaType = mediaType,
                    pageSize = PAGE_SIZE
                ).listMap(MovieEntity::asMovieModel)
            },
            fetch = { networkDataSource.getByMediaType(mediaType.asNetworkMediaType()) },
            saveFetchResult = { response ->
                databaseDataSource.deleteByMediaTypeAndInsertAll(
                    mediaType = mediaType,
                    movies = response.results.map { it.asMovieEntity(mediaType) }
                )
            }
        )
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagingByMediaType(
        mediaTypeModel: MediaTypeModel.Movie
    ): Flow<PagingData<MovieModel>> {
        val mediaType = mediaTypeModel.asMediaType()
        return Pager(
            config = defaultPagingConfig,
            remoteMediator = MovieRemoteMediator(databaseDataSource, networkDataSource, mediaType),
            pagingSourceFactory = { databaseDataSource.getPagingByMediaType(mediaType) }
        ).flow.pagingMap(MovieEntity::asMovieModel)
    }

    override fun search(query: String): Flow<PagingData<MovieModel>> = Pager(
        config = defaultPagingConfig,
        pagingSourceFactory = { SearchMoviePagingSource(query, networkDataSource) }
    ).flow
}
