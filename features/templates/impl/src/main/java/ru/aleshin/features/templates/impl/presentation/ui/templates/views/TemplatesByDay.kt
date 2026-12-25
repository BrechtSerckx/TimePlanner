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

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.aleshin.core.presentation.models.categories.MainCategoryDetailsUi
import ru.aleshin.core.presentation.models.templates.TemplateUi
import ru.aleshin.core.utils.extensions.duration
import ru.aleshin.features.templates.impl.presentation.models.fetchWeekDates
import ru.aleshin.features.templates.impl.presentation.models.repeatingOn
import ru.aleshin.features.templates.impl.presentation.theme.TemplatesThemeRes
import ru.aleshin.features.templates.impl.presentation.theme.tokens.fetchTemplatesCategoryColors
import ru.aleshin.timeplanner.core.ui.views.toMinutesOrHoursTitle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A week of repeating templates, day by day.
 */
@Composable
internal fun TemplatesByDay(
    modifier: Modifier = Modifier,
    templates: List<TemplateUi>,
    notRepeatingCount: Int,
    categories: List<MainCategoryDetailsUi>,
    contentPadding: PaddingValues,
    onUpdate: (old: TemplateUi, new: TemplateUi) -> Unit,
) {
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    var editedTemplateId by rememberSaveable { mutableStateOf<Long?>(null) }
    val dates = remember(weekOffset) { fetchWeekDates(Date(), weekOffset) }
    val dayFormat = remember { SimpleDateFormat("EEEE d", Locale.getDefault()) }
    val rangeFormat = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "week") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { weekOffset-- }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = TemplatesThemeRes.strings.previousWeekDesc,
                    )
                }
                Text(
                    modifier = Modifier.weight(1f),
                    text = "${rangeFormat.format(dates.first())} – ${rangeFormat.format(dates.last())}",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
                IconButton(onClick = { weekOffset++ }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = TemplatesThemeRes.strings.nextWeekDesc,
                    )
                }
            }
        }
        dates.forEach { date ->
            val dayTemplates = templates.repeatingOn(date)
            item(key = "day_${date.time}") {
                val total = dayTemplates.sumOf { duration(it.startTime, it.endTime) }
                Row(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp)) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = dayFormat.format(date),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = if (dayTemplates.isEmpty()) {
                            TemplatesThemeRes.strings.emptyDayTitle
                        } else {
                            "${dayTemplates.size} · ${total.toMinutesOrHoursTitle()}"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            items(dayTemplates, key = { "${date.time}_${it.templateId}" }) { template ->
                TemplatesByDayItem(
                    template = template,
                    onClick = { editedTemplateId = template.templateId },
                )
            }
        }
        if (notRepeatingCount > 0) {
            item(key = "not_repeating") {
                Text(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    text = TemplatesThemeRes.strings.notRepeatingFormat.format(notRepeatingCount),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }

    val editedTemplate = templates.find { it.templateId == editedTemplateId }
    if (editedTemplate != null) {
        TemplateEditorDialog(
            categories = categories,
            model = editedTemplate,
            onDismiss = { editedTemplateId = null },
            onConfirm = { updated ->
                onUpdate(editedTemplate, updated)
                editedTemplateId = null
            },
        )
    }
}

@Composable
private fun TemplatesByDayItem(
    modifier: Modifier = Modifier,
    template: TemplateUi,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val timeFormat = remember { DateFormat.getTimeFormat(context) }
    val categoryTitle = template.category.fetchName() ?: TemplatesThemeRes.strings.subCategoryEmptyTitle
    val subCategoryTitle = template.subCategory?.name?.takeIf { it.isNotBlank() }
    val colors = fetchTemplatesCategoryColors(template.category.id)

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(32.dp)
                    .background(colors.accent, MaterialTheme.shapes.extraSmall),
            )
            Text(
                modifier = Modifier.width(104.dp),
                text = "${timeFormat.format(template.startTime)}–${timeFormat.format(template.endTime)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                modifier = Modifier.weight(1f),
                text = listOfNotNull(categoryTitle, subCategoryTitle).joinToString(" › "),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
