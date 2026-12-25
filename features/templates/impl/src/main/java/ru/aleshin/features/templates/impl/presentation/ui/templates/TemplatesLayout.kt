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
package ru.aleshin.features.templates.impl.presentation.ui.templates

import ru.aleshin.features.templates.impl.presentation.ui.templates.views.TemplatesByDay
import ru.aleshin.features.templates.impl.presentation.theme.TemplatesThemeRes
import ru.aleshin.features.templates.impl.presentation.models.TemplatesViewTypeUi
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.aleshin.features.templates.impl.presentation.ui.templates.contract.TemplatesEvent
import ru.aleshin.features.templates.impl.presentation.ui.templates.contract.TemplatesState
import ru.aleshin.features.templates.impl.presentation.ui.templates.views.TemplatesGridPlaceholder
import ru.aleshin.timeplanner.core.ui.views.AdaptiveLayoutInfo
import ru.aleshin.timeplanner.core.ui.views.animations.AnimatedLoadingContent

/**
 * @author Stanislav Aleshin on 28.07.2026.
 */
@Composable
internal fun TemplatesLayout(
    modifier: Modifier = Modifier,
    state: TemplatesState,
    adaptiveLayoutInfo: AdaptiveLayoutInfo,
    onCreateTemplate: () -> Unit,
    onEvent: (TemplatesEvent) -> Unit,
) {
    Column(modifier = modifier) {
        TemplatesViewTypeChooser(
            viewType = state.viewType,
            onChangeViewType = { onEvent(TemplatesEvent.ChangedViewType(it)) },
        )
        val contentModifier = Modifier.fillMaxWidth().weight(1f)
        val templatesData = state.templatesData
        if (state.viewType == TemplatesViewTypeUi.BY_DAY && templatesData != null) {
            TemplatesByDay(
                modifier = contentModifier,
                templates = templatesData.activeTemplates,
                notRepeatingCount = templatesData.inactiveTemplates.size,
                categories = state.categories,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                onUpdate = { old, new -> onEvent(TemplatesEvent.UpdateTemplate(old, new)) },
            )
        } else {
            TemplatesByActivity(
                modifier = contentModifier,
                state = state,
                adaptiveLayoutInfo = adaptiveLayoutInfo,
                onCreateTemplate = onCreateTemplate,
                onEvent = onEvent,
            )
        }
    }
}

@Composable
private fun TemplatesViewTypeChooser(
    modifier: Modifier = Modifier,
    viewType: TemplatesViewTypeUi,
    onChangeViewType: (TemplatesViewTypeUi) -> Unit,
) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TemplatesViewTypeUi.entries.forEach { type ->
            FilterChip(
                selected = viewType == type,
                onClick = { onChangeViewType(type) },
                label = {
                    Text(
                        text = when (type) {
                            TemplatesViewTypeUi.BY_ACTIVITY -> TemplatesThemeRes.strings.byActivityTitle
                            TemplatesViewTypeUi.BY_DAY -> TemplatesThemeRes.strings.byDayTitle
                        },
                    )
                },
            )
        }
    }
}

@Composable
private fun TemplatesByActivity(
    modifier: Modifier = Modifier,
    state: TemplatesState,
    adaptiveLayoutInfo: AdaptiveLayoutInfo,
    onCreateTemplate: () -> Unit,
    onEvent: (TemplatesEvent) -> Unit,
) {
    val templatesData = state.templatesData

    when {
        adaptiveLayoutInfo.useTemplatesSupportingPaneLayout -> TemplatesSupportingPaneLayout(
            modifier = modifier,
            state = state,
            adaptiveLayoutInfo = adaptiveLayoutInfo,
            onCreateTemplate = onCreateTemplate,
            onEvent = onEvent,
        )
        else -> AnimatedLoadingContent(
            modifier = modifier,
            isLoading = templatesData == null,
            targetValue = templatesData,
            label = "TemplatesSinglePane",
        ) { data ->
            if (data != null) {
                TemplatesGrid(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    templatesData = data,
                    columns = GridCells.Fixed(COMPACT_COLUMN_COUNT),
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 88.dp),
                    horizontalSpacing = 10.dp,
                    showPattern = true,
                    onEvent = onEvent,
                )
            } else {
                TemplatesGridPlaceholder(
                    modifier = Modifier.fillMaxSize(),
                    columns = GridCells.Fixed(COMPACT_COLUMN_COUNT),
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 88.dp),
                    horizontalSpacing = 10.dp,
                    showPattern = true,
                )
            }
        }
    }
}

internal val AdaptiveLayoutInfo.useTemplatesSupportingPaneLayout: Boolean
    get() = isBookPosture || (!isCompactWidth && !isMediumWidth && !isExpandedWidth)

private const val COMPACT_COLUMN_COUNT = 2
