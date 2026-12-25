/*
 * Copyright 2026 Stanislav Aleshin
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ru.aleshin.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import ru.aleshin.core.domain.entities.categories.OneOffHome
import ru.aleshin.core.domain.repository.OneOffHomeRepository
import javax.inject.Inject

/**
 * Stored in SharedPreferences rather than the Room settings database, so that this fork never
 * takes a schema version number which upstream may later use.
 */
class OneOffHomeRepositoryImpl @Inject constructor(
    private val context: Context,
) : OneOffHomeRepository {

    private val preferences by lazy {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    override fun fetchHome() = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(readHome())
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(readHome())
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }.conflate()

    override suspend fun updateHome(home: OneOffHome) {
        preferences.edit()
            .putLong(KEY_MAIN, home.mainCategoryId)
            .putLong(KEY_SUB, home.subCategoryId ?: NO_ID)
            .apply()
    }

    private fun readHome(): OneOffHome? {
        val mainId = preferences.getLong(KEY_MAIN, NO_ID)
        if (mainId == NO_ID) return null
        val subId = preferences.getLong(KEY_SUB, NO_ID)
        return OneOffHome(mainId, subId.takeIf { it != NO_ID })
    }

    private companion object {
        const val PREFERENCES_NAME = "one_off_home"
        const val KEY_MAIN = "main_category_id"
        const val KEY_SUB = "sub_category_id"
        const val NO_ID = -1L
    }
}
