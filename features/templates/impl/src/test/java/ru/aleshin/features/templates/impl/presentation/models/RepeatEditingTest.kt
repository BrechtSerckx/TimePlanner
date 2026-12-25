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
package ru.aleshin.features.templates.impl.presentation.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.aleshin.core.domain.entities.template.RepeatTime
import ru.aleshin.core.presentation.models.categories.MainCategoryUi
import ru.aleshin.core.presentation.models.templates.TemplateUi
import ru.aleshin.core.utils.functional.WeekDay
import java.util.Date

internal class RepeatEditingTest {

    private val monday = listOf<RepeatTime>(RepeatTime.WeekDays(WeekDay.MONDAY))

    private fun template(repeatTimes: List<RepeatTime>, enabled: Boolean) = TemplateUi(
        templateId = 1,
        startTime = Date(0),
        endTime = Date(1),
        category = MainCategoryUi(),
        repeatEnabled = enabled,
        repeatTimes = repeatTimes,
    )

    @Test
    fun firstRepeatsStartRepeating() {
        assertTrue(isRepeatEnabledAfterEdit(null, monday))
        assertTrue(isRepeatEnabledAfterEdit(template(emptyList(), false), monday))
    }

    @Test
    fun existingRepeatsStayPausedOrRunning() {
        assertFalse(isRepeatEnabledAfterEdit(template(monday, false), monday))
        assertTrue(isRepeatEnabledAfterEdit(template(monday, true), monday))
    }

    @Test
    fun noRepeatsIsNeverEnabled() {
        assertFalse(isRepeatEnabledAfterEdit(null, emptyList()))
        assertFalse(isRepeatEnabledAfterEdit(template(monday, true), emptyList()))
    }
}
