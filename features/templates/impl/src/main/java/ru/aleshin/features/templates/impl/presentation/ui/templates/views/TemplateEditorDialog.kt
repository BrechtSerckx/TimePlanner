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

import ru.aleshin.features.templates.impl.presentation.models.isRepeatEnabledAfterEdit
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.aleshin.core.domain.entities.tasks.TaskPriority
import ru.aleshin.timeplanner.core.ui.theme.TimePlannerRes
import ru.aleshin.timeplanner.core.ui.views.DialogButtons
import ru.aleshin.timeplanner.core.ui.views.MultiTimePickerDialog
import ru.aleshin.core.utils.extensions.generateUniqueKey
import ru.aleshin.core.utils.extensions.setHoursAndMinutes
import ru.aleshin.core.utils.extensions.shiftDay
import ru.aleshin.core.presentation.models.categories.MainCategoryDetailsUi
import ru.aleshin.core.presentation.models.categories.MainCategoryUi
import ru.aleshin.core.presentation.models.templates.TemplateUi
import ru.aleshin.features.templates.impl.presentation.theme.TemplatesThemeRes
import ru.aleshin.features.templates.impl.presentation.ui.common.CompactCategoryChooser
import ru.aleshin.features.templates.impl.presentation.ui.common.CompactSubCategoryChooser
import ru.aleshin.features.templates.impl.presentation.ui.common.PriorityChooser
import java.util.Calendar
import java.util.Date

/**
 * @author Stanislav Aleshin on 04.06.2023.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun TemplateEditorDialog(
    modifier: Modifier = Modifier,
    categories: List<MainCategoryDetailsUi>,
    model: TemplateUi?,
    onDismiss: () -> Unit,
    onConfirm: (TemplateUi) -> Unit,
) {
    val scrollState = rememberScrollState()
    var mainCategory by remember { mutableStateOf(model?.category ?: MainCategoryUi()) }
    var isEnableNotification by remember { mutableStateOf(model?.isEnableNotification ?: true) }
    var isConsiderInStatistics by remember { mutableStateOf(model?.isConsiderInStatistics ?: true) }
    var subCategory by remember { mutableStateOf(model?.subCategory) }

    var startMillis by rememberSaveable { mutableStateOf(model?.startTime?.time ?: midnight()) }
    var endMillis by rememberSaveable { mutableStateOf(model?.endTime?.time ?: midnight()) }

    var priority by remember { mutableStateOf(model?.priority ?: TaskPriority.STANDARD) }

    var repeatTimes by remember { mutableStateOf(model?.repeatTimes ?: emptyList()) }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.width(328.dp).wrapContentHeight(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column {
                TemplateEditorDialogHeader()
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .height(400.dp)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 0.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CompactCategoryChooser(
                        allCategories = categories,
                        selectedCategory = mainCategory,
                        onCategoryChange = { mainCategory = it; subCategory = null },
                    )
                    CompactSubCategoryChooser(
                        allCategories = categories,
                        selectedMainCategory = mainCategory,
                        selectedSubCategory = subCategory,
                        onSubCategoryChange = { subCategory = it },
                    )
                    TemplateEditorTimeChooser(
                        time = Date(startMillis),
                        label = TemplatesThemeRes.strings.startTimeLabel,
                        icon = TemplatesThemeRes.icons.startTime,
                        onTimeChange = { startMillis = it.time },
                    )
                    TemplateEditorTimeChooser(
                        time = Date(endMillis),
                        label = TemplatesThemeRes.strings.endTimeLabel,
                        icon = TemplatesThemeRes.icons.endTime,
                        onTimeChange = { endMillis = it.time },
                    )
                    TemplateEditorRepeatChooser(
                        repeatTimes = repeatTimes,
                        onAddRepeat = { repeatTimes = repeatTimes + it },
                        onDeleteRepeat = { repeatTimes = repeatTimes - it },
                    )
                    TemplateEditorNotificationChooser(
                        isEnableNotification = isEnableNotification,
                        onNotificationEnabledChange = { isEnableNotification = it },
                    )
                    TemplateEditorStatisticsChooser(
                        isConsiderInStatistics = isConsiderInStatistics,
                        onStatisticsConsiderChange = { isConsiderInStatistics = it },
                    )
                    PriorityChooser(
                        priority = priority,
                        onPriorityChange = { priority = it },
                    )
                }

                DialogButtons(
                    enabledConfirm = mainCategory.id != 0L,
                    confirmTitle = when (model != null) {
                        true -> TimePlannerRes.strings.okConfirmTitle
                        false -> TemplatesThemeRes.strings.dialogCreateTitle
                    },
                    onConfirmClick = {
                        val startTime = todayAt(startMillis)
                        val endTime = todayAt(endMillis).let { endTime ->
                            if (endTime > startTime) endTime else endTime.shiftDay(1)
                        }
                        val template = TemplateUi(
                            templateId = model?.templateId ?: generateUniqueKey(),
                            startTime = startTime,
                            endTime = endTime,
                            category = mainCategory,
                            subCategory = subCategory,
                            isEnableNotification = isEnableNotification,
                            isConsiderInStatistics = isConsiderInStatistics,
                            priority = priority,
                            repeatEnabled = isRepeatEnabledAfterEdit(model, repeatTimes),
                            repeatTimes = repeatTimes,
                        )
                        onConfirm(template)
                    },
                    onCancelClick = onDismiss,
                )
            }
        }
    }
}

@Composable
internal fun TemplateEditorTimeChooser(
    modifier: Modifier = Modifier,
    time: Date,
    label: String,
    icon: Int,
    onTimeChange: (Date) -> Unit,
) {
    val context = LocalContext.current
    val timeFormat = remember { DateFormat.getTimeFormat(context) }
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            onClick = { isPickerOpen = true },
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = timeFormat.format(time),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
    if (isPickerOpen) {
        MultiTimePickerDialog(
            headerTitle = label,
            initTime = time,
            onDismissRequest = { isPickerOpen = false },
            onSelectedTime = {
                onTimeChange(it)
                isPickerOpen = false
            },
        )
    }
}

private fun midnight() = Calendar.getInstance().setHoursAndMinutes(hour = 0, minute = 0).time.time

/** The hour and minute of [millis], placed on today's date. */
private fun todayAt(millis: Long): Date {
    val source = Calendar.getInstance().apply { timeInMillis = millis }
    return Calendar.getInstance().setHoursAndMinutes(
        hour = source.get(Calendar.HOUR_OF_DAY),
        minute = source.get(Calendar.MINUTE),
    ).time
}

@Composable
internal fun TemplateEditorNotificationChooser(
    modifier: Modifier = Modifier,
    isEnableNotification: Boolean,
    onNotificationEnabledChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            painter = painterResource(id = TemplatesThemeRes.icons.notification),
            contentDescription = TemplatesThemeRes.strings.notificationLabel,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = TemplatesThemeRes.strings.notificationLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Switch(checked = isEnableNotification, onCheckedChange = onNotificationEnabledChange)
        }
    }
}

@Composable
internal fun TemplateEditorStatisticsChooser(
    modifier: Modifier = Modifier,
    isConsiderInStatistics: Boolean,
    onStatisticsConsiderChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            painter = painterResource(id = TemplatesThemeRes.icons.info),
            contentDescription = TemplatesThemeRes.strings.statisticsLabel,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = TemplatesThemeRes.strings.statisticsLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Switch(checked = isConsiderInStatistics, onCheckedChange = onStatisticsConsiderChange)
        }
    }
}

@Composable
internal fun TemplateEditorDialogHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(top = 24.dp, bottom = 12.dp, start = 24.dp, end = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = TemplatesThemeRes.strings.templateEditorHeader,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

