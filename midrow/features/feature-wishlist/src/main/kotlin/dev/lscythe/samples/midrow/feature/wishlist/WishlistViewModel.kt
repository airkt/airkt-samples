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

package dev.lscythe.samples.midrow.feature.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.lscythe.samples.midrow.core.common.result.handle
import dev.lscythe.samples.midrow.core.domain.model.MovieDetailsModel
import dev.lscythe.samples.midrow.core.domain.model.TvShowDetailsModel
import dev.lscythe.samples.midrow.core.domain.usecase.GetWishlistMoviesUseCase
import dev.lscythe.samples.midrow.core.domain.usecase.GetWishlistTvShowsUseCase
import dev.lscythe.samples.midrow.core.ui.common.EventHandler
import dev.lscythe.samples.midrow.core.ui.mapper.asMovieDetails
import dev.lscythe.samples.midrow.core.ui.mapper.asTvShowDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val getWishlistMoviesUseCase: GetWishlistMoviesUseCase,
    private val getWishlistTvShowsUseCase: GetWishlistTvShowsUseCase
) : ViewModel(), EventHandler<WishlistEvent> {
    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState = _uiState.asStateFlow()

    private var moviesJob = getMoviesJob()
    private var tvShowsJob = getTvShowsJob()

    override fun onEvent(event: WishlistEvent) = when (event) {
        WishlistEvent.RefreshMovies -> onRefreshMovies()
        WishlistEvent.RefreshTvShows -> onRefreshTvShows()
        WishlistEvent.Retry -> onRetry()
        WishlistEvent.ClearError -> onClearError()
    }

    private fun onRefreshMovies() {
        moviesJob.cancel()
        moviesJob = getMoviesJob()
    }

    private fun onRefreshTvShows() {
        tvShowsJob.cancel()
        tvShowsJob = getTvShowsJob()
    }

    private fun onRetry() {
        onClearError()
        onRefreshMovies()
        onRefreshTvShows()
    }

    private fun onClearError() = _uiState.update { it.copy(error = null) }

    private fun getMoviesJob() = viewModelScope.launch {
        getWishlistMoviesUseCase().handle {
            onLoading { movies ->
                _uiState.update {
                    it.copy(
                        movies = movies?.map(MovieDetailsModel::asMovieDetails).orEmpty(),
                        isMoviesLoading = true
                    )
                }
            }
            onSuccess { movies ->
                _uiState.update {
                    it.copy(
                        movies = movies.map(MovieDetailsModel::asMovieDetails),
                        isMoviesLoading = false
                    )
                }
            }
            onFailure(::handleFailure)
        }
    }

    private fun getTvShowsJob() = viewModelScope.launch {
        getWishlistTvShowsUseCase().handle {
            onLoading { tvShows ->
                _uiState.update {
                    it.copy(
                        tvShows = tvShows?.map(TvShowDetailsModel::asTvShowDetails).orEmpty(),
                        isTvShowsLoading = true
                    )
                }
            }
            onSuccess { tvShows ->
                _uiState.update {
                    it.copy(
                        tvShows = tvShows.map(TvShowDetailsModel::asTvShowDetails),
                        isTvShowsLoading = false
                    )
                }
            }
            onFailure(::handleFailure)
        }
    }

    private fun handleFailure(error: Throwable) = _uiState.update {
        it.copy(
            error = error,
            isOfflineModeAvailable = it.movies.isNotEmpty() || it.tvShows.isNotEmpty(),
            isMoviesLoading = false,
            isTvShowsLoading = false
        )
    }
}
