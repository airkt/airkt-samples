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

package dev.lscythe.samples.galepod.ui.home

import com.rometools.rome.io.SyndFeedInput
import dev.lscythe.samples.galepod.core.data.database.dao.TransactionRunner
import dev.lscythe.samples.galepod.core.data.database.model.Category
import dev.lscythe.samples.galepod.core.data.database.model.Podcast
import dev.lscythe.samples.galepod.core.data.network.PodcastsFetcher
import dev.lscythe.samples.galepod.core.data.repository.CategoryStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastsRepository
import dev.lscythe.samples.galepod.core.data.testing.repository.TestCategoryStore
import dev.lscythe.samples.galepod.core.data.testing.repository.TestEpisodeStore
import dev.lscythe.samples.galepod.core.data.testing.repository.TestPodcastStore
import dev.lscythe.samples.galepod.core.domain.FilterableCategoriesUseCase
import dev.lscythe.samples.galepod.core.domain.PodcastCategoryFilterUseCase
import dev.lscythe.samples.galepod.core.player.MockEpisodePlayer
import dev.lscythe.samples.galepod.player.FakeSharedPreferences
import dev.lscythe.samples.galepod.player.SharedPreferencesPlaybackStateStore
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.OkHttpClient

private class CategoryStoreFailingOnce(private val store: CategoryStore = TestCategoryStore()) : CategoryStore by store {
    private var hasFailed = false

    override fun categoriesSortedByPodcastCount(limit: Int): Flow<List<Category>> = flow {
        if (!hasFailed) {
            hasFailed = true
            throw IOException()
        }
        emitAll(store.categoriesSortedByPodcastCount(limit))
    }
}

private object NoTransaction : TransactionRunner {
    override suspend fun invoke(tx: suspend () -> Unit) = tx()
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest :
    FunSpec({
        afterTest { Dispatchers.resetMain() }

        test("the library holds every followed podcast") {
            runTest {
                val viewModel = homeViewModel(podcasts = 12)

                viewModel.state.value.featuredPodcasts shouldHaveSize 12
            }
        }

        test("retry brings the page back after a failure") {
            runTest {
                val viewModel = homeViewModel(podcasts = 1, categoryStore = CategoryStoreFailingOnce())
                viewModel.state.value.hasFailed shouldBe true

                viewModel.refresh()
                advanceUntilIdle()

                viewModel.state.value.hasFailed shouldBe false
                viewModel.state.value.featuredPodcasts shouldHaveSize 1
            }
        }

        test("says that a refresh failed and keeps the podcasts") {
            runTest {
                val viewModel = homeViewModel(podcasts = 1)

                viewModel.refresh()
                advanceUntilIdle()

                viewModel.state.value.hasRefreshFailed shouldBe true
                viewModel.state.value.featuredPodcasts shouldHaveSize 1
            }
        }

        test("a refresh is a first load only while nothing is saved") {
            runTest {
                val neverAnswers = TestCoroutineScheduler()
                val withoutPodcasts = homeViewModel(podcasts = 0, network = neverAnswers)
                val withPodcasts = homeViewModel(podcasts = 1, network = neverAnswers)
                withPodcasts.refresh()
                advanceUntilIdle()

                withoutPodcasts.state.value.isFirstLoad shouldBe true
                withPodcasts.state.value.isLoading shouldBe true
                withPodcasts.state.value.isFirstLoad shouldBe false
            }
        }

        test("search results name the words they answer") {
            runTest {
                val viewModel = homeViewModel(podcasts = 1)

                viewModel.onHomeAction(HomeAction.SearchQueryChanged(" nothing "))
                runCurrent()
                viewModel.state.value.searchResults.query shouldBe ""
                advanceUntilIdle()

                viewModel.state.value.searchResults.query shouldBe "nothing"
            }
        }
    })

@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun TestScope.homeViewModel(
    podcasts: Int,
    categoryStore: CategoryStore = TestCategoryStore(),
    network: TestCoroutineScheduler = testScheduler,
): HomeViewModel {
    val dispatcher = StandardTestDispatcher(testScheduler)
    Dispatchers.setMain(dispatcher)
    val podcastStore = TestPodcastStore()
    repeat(podcasts) {
        podcastStore.followPodcast("podcast-$it")
        podcastStore.addPodcast(Podcast(uri = "podcast-$it", title = "Podcast $it"))
    }
    val episodeStore = TestEpisodeStore()
    val offlineClient = OkHttpClient.Builder().addInterceptor { throw IOException("offline") }.build()
    val viewModel = HomeViewModel(
        podcastsRepository = PodcastsRepository(
            PodcastsFetcher(offlineClient, SyndFeedInput(), StandardTestDispatcher(network)),
            podcastStore,
            episodeStore,
            categoryStore,
            NoTransaction,
            dispatcher,
            replacementFeeds = emptySet(),
        ),
        podcastStore = podcastStore,
        episodeStore = episodeStore,
        podcastCategoryFilterUseCase = PodcastCategoryFilterUseCase(categoryStore),
        filterableCategoriesUseCase = FilterableCategoriesUseCase(categoryStore),
        episodePlayer = MockEpisodePlayer(dispatcher),
        playbackStateStore = SharedPreferencesPlaybackStateStore(FakeSharedPreferences()),
    )
    backgroundScope.launch { viewModel.state.collect {} }
    advanceUntilIdle()
    return viewModel
}
