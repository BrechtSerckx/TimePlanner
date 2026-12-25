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
package ru.aleshin.features.templates.impl.presentation.ui.templates.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.aleshin.core.domain.entities.template.RepeatTime
import ru.aleshin.features.templates.impl.presentation.theme.TemplatesThemeRes
import ru.aleshin.timeplanner.core.ui.mappers.mapToString

/** The repeats chosen so far, each removable, and a button opening the same menu as on a template card. */
@Composable
internal fun TemplateEditorRepeatChooser(
    modifier: Modifier = Modifier,
    repeatTimes: List<RepeatTime>,
    onAddRepeat: (RepeatTime) -> Unit,
    onDeleteRepeat: (RepeatTime) -> Unit,
) {
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (repeatTimes.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeatTimes.forEach { repeatTime ->
                    InputChip(
                        selected = false,
                        onClick = { onDeleteRepeat(repeatTime) },
                        label = { Text(repeatTime.fetchLabel()) },
                        trailingIcon = {
                            Icon(
                                modifier = Modifier.size(16.dp),
                                imageVector = Icons.Outlined.Close,
                                contentDescription = TemplatesThemeRes.strings.deleteTitle,
                            )
                        },
                    )
                }
            }
        }
        Box {
            AssistChip(
                onClick = { isMenuExpanded = true },
                label = { Text(TemplatesThemeRes.strings.addRepeatTitle) },
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                        painter = painterResource(TemplatesThemeRes.icons.updateRepeat),
                        contentDescription = null,
                    )
                },
            )
            RepeatTimeMenu(
                isExpanded = isMenuExpanded,
                selectedTimes = repeatTimes,
                onDismiss = { isMenuExpanded = false },
                onAddRepeat = onAddRepeat,
                onDeleteRepeat = onDeleteRepeat,
            )
        }
    }
}

@Composable
private fun RepeatTime.fetchLabel() = when (this) {
    is RepeatTime.WeekDays -> day.mapToString()
    is RepeatTime.WeekDayInMonth -> "$weekNumber · ${day.mapToString()}"
    is RepeatTime.MonthDay -> dayNumber.toString()
    is RepeatTime.YearDay -> "${month.mapToString()} $dayNumber"
}
