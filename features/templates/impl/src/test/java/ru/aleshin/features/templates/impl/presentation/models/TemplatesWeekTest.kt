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

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.aleshin.core.domain.entities.template.RepeatTime
import ru.aleshin.core.presentation.models.categories.MainCategoryUi
import ru.aleshin.core.presentation.models.templates.TemplateUi
import ru.aleshin.core.utils.functional.WeekDay
import java.util.Calendar
import java.util.Date

internal class TemplatesWeekTest {

    // Wednesday 23 December 2026.
    private val wednesday = date(2026, Calendar.DECEMBER, 23, 15)

    private fun date(year: Int, month: Int, day: Int, hour: Int): Date {
        return Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, 0)
        }.time
    }

    private fun template(id: Long, hour: Int, enabled: Boolean = true) = TemplateUi(
        templateId = id,
        startTime = date(2026, Calendar.JANUARY, 1, hour),
        endTime = date(2026, Calendar.JANUARY, 1, hour + 1),
        category = MainCategoryUi(id = 1),
        repeatEnabled = enabled,
        repeatTimes = listOf(RepeatTime.WeekDays(WeekDay.WEDNESDAY)),
    )

    @Test
    fun weekHasSevenDaysAroundToday() {
        val week = fetchWeekDates(wednesday, 0)

        assertEquals(7, week.size)
        assertEquals(date(2026, Calendar.DECEMBER, 23, 0), week.single { it.date == 23 })
    }

    @Test
    fun offsetMovesByWholeWeeks() {
        val thisWeek = fetchWeekDates(wednesday, 0)
        val nextWeek = fetchWeekDates(wednesday, 1)

        assertEquals(thisWeek.first().date + 7, nextWeek.first().date)
    }

    @Test
    fun dayListsEnabledTemplatesByStartTime() {
        val templates = listOf(template(1, 18), template(2, 7), template(3, 9, enabled = false))

        assertEquals(listOf(2L, 1L), templates.repeatingOn(wednesday).map { it.templateId })
        assertEquals(emptyList<TemplateUi>(), templates.repeatingOn(date(2026, Calendar.DECEMBER, 24, 0)))
    }
}
