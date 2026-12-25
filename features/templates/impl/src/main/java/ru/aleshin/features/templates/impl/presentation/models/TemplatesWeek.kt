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

import ru.aleshin.core.presentation.models.templates.TemplateUi
import ru.aleshin.core.utils.extensions.shiftDay
import ru.aleshin.core.utils.extensions.startThisDay
import java.util.Calendar
import java.util.Date

private const val DAYS_IN_WEEK = 7

/** The seven dates of the week [weekOffset] weeks away from the one containing [today]. */
internal fun fetchWeekDates(today: Date, weekOffset: Int): List<Date> {
    val calendar = Calendar.getInstance().apply { time = today.startThisDay() }
    val daysFromWeekStart = Math.floorMod(
        calendar.get(Calendar.DAY_OF_WEEK) - calendar.firstDayOfWeek,
        DAYS_IN_WEEK,
    )
    val weekStart = today.startThisDay().shiftDay(weekOffset * DAYS_IN_WEEK - daysFromWeekStart)

    return List(DAYS_IN_WEEK) { day -> weekStart.shiftDay(day) }
}

/** The templates which repeat on [date], in the order they start during the day. */
internal fun List<TemplateUi>.repeatingOn(date: Date): List<TemplateUi> {
    return filter { template ->
        template.repeatEnabled && template.repeatTimes.any { it.checkDateIsRepeat(date) }
    }.sortedBy { template -> template.startTime.minuteOfDay() }
}

private fun Date.minuteOfDay(): Int {
    val calendar = Calendar.getInstance().also { it.time = this }
    return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
}
