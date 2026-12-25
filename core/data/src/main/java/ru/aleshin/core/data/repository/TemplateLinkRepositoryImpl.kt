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
import ru.aleshin.core.domain.repository.TemplateLinkRepository
import javax.inject.Inject

/**
 * Stored in SharedPreferences rather than the Room settings database, so that this fork never
 * takes a schema version number which upstream may later use.
 */
class TemplateLinkRepositoryImpl @Inject constructor(
    private val context: Context,
) : TemplateLinkRepository {

    private val preferences by lazy {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    override fun fetchAutoUnlink() = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { preferences, _ ->
            trySend(preferences.getBoolean(KEY_AUTO_UNLINK, false))
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(preferences.getBoolean(KEY_AUTO_UNLINK, false))
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }.conflate()

    override suspend fun updateAutoUnlink(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_AUTO_UNLINK, enabled).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "template_link"
        const val KEY_AUTO_UNLINK = "auto_unlink"
    }
}
