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

import java.text.Normalizer

/** A category, optionally narrowed to one of its subcategories, under its displayed names. */
internal data class CategoryCombo(
    val mainCategoryId: Long,
    val subCategoryId: Long?,
    val mainName: String,
    val subName: String?,
) {
    val label: String
        get() = if (subName == null) mainName else "$mainName › $subName"
}

private const val WORD_START_SCORE = 100
private const val SUBSTRING_SCORE = 60
private const val SUBSEQUENCE_SCORE = 30

private val diacritics = Regex("\\p{Mn}+")
private val separators = Regex("[\\s/>›]+")

private fun String.normalized() = Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace(diacritics, "")
    .lowercase()

/**
 * Every word of [query] has to appear in the label, either literally or with letters skipped.
 * Better matches come first; a blank query keeps the original order.
 */
internal fun List<CategoryCombo>.search(query: String): List<CategoryCombo> {
    val tokens = query.normalized().split(separators).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return this

    return mapNotNull { combo ->
        val label = combo.label.normalized()
        val scores = tokens.map { token -> matchScore(token, label) ?: return@mapNotNull null }
        combo to scores.sum()
    }.sortedWith(
        compareByDescending<Pair<CategoryCombo, Int>> { it.second }.thenBy { it.first.label.length },
    ).map { it.first }
}

private fun matchScore(token: String, label: String): Int? {
    var index = label.indexOf(token)
    if (index >= 0) {
        while (index >= 0) {
            if (index == 0 || !label[index - 1].isLetterOrDigit()) return WORD_START_SCORE
            index = label.indexOf(token, index + 1)
        }
        return SUBSTRING_SCORE
    }
    // Skipped letters: the first one still has to start a word, else almost anything matches.
    return label.indices
        .filter { label[it] == token[0] && (it == 0 || !label[it - 1].isLetterOrDigit()) }
        .mapNotNull { start -> skippedLetters(token, label, start) }
        .minOrNull()
        ?.let { skipped -> (SUBSEQUENCE_SCORE - skipped).coerceAtLeast(1) }
}

private fun skippedLetters(token: String, label: String, start: Int): Int? {
    var position = start
    for (letter in token.drop(1)) {
        position = label.indexOf(letter, position + 1)
        if (position < 0) return null
    }
    return position - start + 1 - token.length
}
