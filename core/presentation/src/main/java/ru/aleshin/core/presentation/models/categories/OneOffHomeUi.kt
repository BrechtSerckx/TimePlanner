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
package ru.aleshin.core.presentation.models.categories

import kotlinx.serialization.Serializable

@Serializable
data class OneOffHomeUi(
    val mainCategoryId: Long,
    val subCategoryId: Long? = null,
) {
    /** `null` when the category it points at no longer exists. */
    fun resolve(categories: List<MainCategoryDetailsUi>): Pair<MainCategoryUi, SubCategoryUi?>? {
        val details = categories.find { it.mainCategory.id == mainCategoryId } ?: return null
        val sub = details.subCategories.find { it.id == subCategoryId }
        return details.mainCategory to sub
    }
}
