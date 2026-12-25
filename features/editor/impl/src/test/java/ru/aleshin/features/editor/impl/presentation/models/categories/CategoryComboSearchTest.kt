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
package ru.aleshin.features.editor.impl.presentation.models.categories

import org.junit.Assert.assertEquals
import org.junit.Test

internal class CategoryComboSearchTest {

    private val combos = listOf(
        CategoryCombo(1, null, "Work", null),
        CategoryCombo(1, 1, "Work", "Code review"),
        CategoryCombo(2, null, "Hobbies", null),
        CategoryCombo(2, 2, "Hobbies", "Woodwork"),
        CategoryCombo(3, 3, "Santé", "Kiné"),
    )

    private fun search(query: String) = combos.search(query).map { it.label }

    @Test
    fun blankQueryKeepsEverything() {
        assertEquals(combos.map { it.label }, search("  "))
    }

    @Test
    fun wordStartBeatsMiddleOfWord() {
        assertEquals(listOf("Work", "Work › Code review", "Hobbies › Woodwork"), search("work"))
    }

    @Test
    fun tokensMayMatchCategoryAndSubcategory() {
        assertEquals(listOf("Work › Code review"), search("wo rev"))
    }

    @Test
    fun lettersMayBeSkipped() {
        assertEquals(listOf("Work › Code review"), search("cdrv"))
    }

    @Test
    fun caseAndAccentsAreIgnored() {
        assertEquals(listOf("Santé › Kiné"), search("SANTE kine"))
    }

    @Test
    fun noMatch() {
        assertEquals(emptyList<String>(), search("xyz"))
    }
}
