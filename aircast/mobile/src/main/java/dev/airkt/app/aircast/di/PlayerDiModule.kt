/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.airkt.app.aircast.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.airkt.app.aircast.core.data.Dispatcher
import dev.airkt.app.aircast.core.data.AirCastDispatchers
import dev.airkt.app.aircast.core.data.repository.EpisodeStore
import dev.airkt.app.aircast.core.player.EpisodePlayer
import dev.airkt.app.aircast.player.Media3EpisodePlayer
import dev.airkt.app.aircast.player.PlaybackStateStore
import dev.airkt.app.aircast.player.SharedPreferencesPlaybackStateStore
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object PlayerDiModule {
    @Provides
    @Singleton
    fun providePlaybackStateStore(
        @ApplicationContext context: Context,
    ): PlaybackStateStore = SharedPreferencesPlaybackStateStore(context)

    @Provides
    @Singleton
    fun provideEpisodePlayer(
        @ApplicationContext context: Context,
        @Dispatcher(AirCastDispatchers.Main) mainDispatcher: CoroutineDispatcher,
        episodeStore: EpisodeStore,
        playbackStateStore: PlaybackStateStore,
    ): EpisodePlayer = Media3EpisodePlayer(
        context = context,
        mainDispatcher = mainDispatcher,
        episodeStore = episodeStore,
        playbackStateStore = playbackStateStore,
    )
}
