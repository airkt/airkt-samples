/*
 * Copyright 2020 The Android Open Source Project
 * Modified by AirKt for Galepod, 2026.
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

package dev.lscythe.samples.galepod.core.data.network

import okhttp3.Interceptor

/** Feeds that take the place of the real ones, with the interceptor that answers them. */
class ReplacementFeeds(val urls: List<String>, val interceptor: Interceptor)

internal val PodcastFeedUrls = listOf(
    "https://feeds.libsyn.com/244409/rss", // Now in Android
    "https://feeds.feedburner.com/blogspot/AndroidDevelopersBackstage", // Android Developers Backstage
    "https://www.omnycontent.com/d/playlist/aaea4e69-af51-495e-afc9-a9760146922b/" +
        "dc5b55ca-5f00-4063-b47f-ab870163d2b7/ca63aa52-ef7b-43ee-8ba5-ab8701645231/podcast.rss", // No Stupid Questions
    "https://audioboom.com/channels/2399216.rss", // No Such Thing As A Fish
    "https://fragmentedpodcast.com/feed/", // Fragmented
    "https://feeds.megaphone.fm/replyall", // Reply All
    "https://feeds.thisamericanlife.org/talpodcast", // This American Life
    "https://feeds.npr.org/510289/podcast.xml", // Planet Money
    "https://feeds.99percentinvisible.org/99percentinvisible", // 99% Invisible
    "https://www.howstuffworks.com/podcasts/stuff-you-should-know.rss", // Stuff You Should Know
    "https://www.thenakedscientists.com/naked_scientists_podcast.xml", // The Naked Scientists
    "https://rss.art19.com/the-daily", // The Daily
    "https://rss.art19.com/lisk", // LISK: Long Island Serial Killer
    "https://omny.fm/shows/silence-is-not-an-option/playlists/podcast.rss", // Silence Is Not an Option
    "https://audioboom.com/channels/5025217.rss", // Bare With Us
    "https://feeds.simplecast.com/7PvD7RPL", // no longer answers, name unknown
    "https://feeds.buzzsprout.com/1006078.rss", // Food, But We Digress...
    "https://feeds.megaphone.fm/HSW9992617712", // no longer answers, name unknown
)
