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

package dev.lscythe.samples.midrow.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dev.lscythe.samples.midrow.core.data.repository.MovieDetailsRepositoryImpl
import dev.lscythe.samples.midrow.core.data.repository.MovieRepositoryImpl
import dev.lscythe.samples.midrow.core.data.repository.SettingsRepositoryImpl
import dev.lscythe.samples.midrow.core.data.repository.TvShowDetailsRepositoryImpl
import dev.lscythe.samples.midrow.core.data.repository.TvShowRepositoryImpl
import dev.lscythe.samples.midrow.core.data.repository.WishlistRepositoryImpl
import dev.lscythe.samples.midrow.core.domain.repository.MovieDetailsRepository
import dev.lscythe.samples.midrow.core.domain.repository.MovieRepository
import dev.lscythe.samples.midrow.core.domain.repository.SettingsRepository
import dev.lscythe.samples.midrow.core.domain.repository.TvShowDetailsRepository
import dev.lscythe.samples.midrow.core.domain.repository.TvShowRepository
import dev.lscythe.samples.midrow.core.domain.repository.WishlistRepository

@Module
@InstallIn(ViewModelComponent::class)
interface RepositoryModule {
    @Binds
    @ViewModelScoped
    fun bindMovieRepository(movieRepositoryImpl: MovieRepositoryImpl): MovieRepository

    @Binds
    @ViewModelScoped
    fun bindTvShowRepository(tvShowRepositoryImpl: TvShowRepositoryImpl): TvShowRepository

    @Binds
    @ViewModelScoped
    fun bindMovieDetailsRepository(
        movieDetailsRepositoryImpl: MovieDetailsRepositoryImpl
    ): MovieDetailsRepository

    @Binds
    @ViewModelScoped
    fun bindTvShowDetailsRepository(
        tvShowDetailsRepositoryImpl: TvShowDetailsRepositoryImpl
    ): TvShowDetailsRepository

    @Binds
    @ViewModelScoped
    fun bindWishlistRepository(wishlistRepositoryImpl: WishlistRepositoryImpl): WishlistRepository

    @Binds
    @ViewModelScoped
    fun bindSettingsRepository(settingsRepositoryImpl: SettingsRepositoryImpl): SettingsRepository
}
