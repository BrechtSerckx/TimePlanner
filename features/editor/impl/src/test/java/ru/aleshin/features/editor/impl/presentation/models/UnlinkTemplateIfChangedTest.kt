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
package ru.aleshin.features.editor.impl.presentation.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import ru.aleshin.core.utils.functional.TimeRange
import ru.aleshin.features.editor.impl.presentation.models.tasks.TimeTaskEditUi
import ru.aleshin.features.editor.impl.presentation.models.tasks.unlinkTemplateIfChanged
import java.util.Date

internal class UnlinkTemplateIfChangedTest {

    private val linked = TimeTaskEditUi(
        date = Date(0L),
        timeRange = TimeRange(Date(0L), Date(1L)),
        linkedTemplateId = 12L,
        isRepeat = true,
    )

    @Test
    fun changingTheTimeUnlinks() {
        val result = linked.copy(timeRange = TimeRange(Date(0L), Date(2L))).unlinkTemplateIfChanged(linked)

        assertNull(result.linkedTemplateId)
        assertFalse(result.isRepeat)
    }

    @Test
    fun changingOnlyTheNoteKeepsTheLink() {
        val result = linked.copy(note = "milk").unlinkTemplateIfChanged(linked)

        assertEquals(12L, result.linkedTemplateId)
    }
}
