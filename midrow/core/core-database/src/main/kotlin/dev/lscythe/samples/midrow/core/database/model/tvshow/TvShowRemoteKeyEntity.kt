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

package dev.lscythe.samples.midrow.core.database.model.tvshow

import androidx.room.ColumnInfo
import androidx.room.Entity
import dev.lscythe.samples.midrow.core.database.model.common.MediaType
import dev.lscythe.samples.midrow.core.database.util.Constants

@Entity(
    tableName = Constants.Tables.TV_SHOWS_REMOTE_KEYS,
    primaryKeys = [Constants.Fields.ID, Constants.Fields.MEDIA_TYPE]
)
data class TvShowRemoteKeyEntity(
    @ColumnInfo(name = Constants.Fields.ID)
    val id: Int,

    @ColumnInfo(name = Constants.Fields.MEDIA_TYPE)
    val mediaType: MediaType.TvShow,

    @ColumnInfo(name = Constants.Fields.PREV_PAGE)
    val prevPage: Int?,

    @ColumnInfo(name = Constants.Fields.NEXT_PAGE)
    val nextPage: Int?
)
