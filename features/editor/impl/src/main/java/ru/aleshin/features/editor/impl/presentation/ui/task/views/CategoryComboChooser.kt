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
package ru.aleshin.features.editor.impl.presentation.ui.task.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ru.aleshin.core.presentation.models.categories.MainCategoryDetailsUi
import ru.aleshin.core.presentation.models.categories.MainCategoryUi
import ru.aleshin.core.presentation.models.categories.OneOffHomeUi
import ru.aleshin.core.presentation.models.categories.SubCategoryUi
import ru.aleshin.core.utils.functional.Constants
import ru.aleshin.features.editor.impl.presentation.models.categories.CategoryCombo
import ru.aleshin.features.editor.impl.presentation.models.categories.search
import ru.aleshin.features.editor.impl.presentation.theme.EditorThemeRes

/** The second question the sheet asks, after the text has been typed. */
private enum class PickerStep { SEARCH, CHOOSE_PARENT, CHOOSE_HOME }

/** A single "category › subcategory" label which opens a searchable sheet. */
@Composable
internal fun CategoryComboChooser(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    isError: Boolean,
    mainCategory: MainCategoryUi?,
    subCategory: SubCategoryUi?,
    allCategories: List<MainCategoryDetailsUi>,
    oneOffHome: OneOffHomeUi?,
    onEditCategory: (MainCategoryUi) -> Unit,
    onEditSubCategory: (SubCategoryUi) -> Unit,
    onManageCategories: () -> Unit,
    onCategoriesChange: (MainCategoryUi, SubCategoryUi?) -> Unit,
    onCreateCategory: (String) -> Unit,
    onCreateSubCategory: (String, MainCategoryUi) -> Unit,
    onOneOff: (String, MainCategoryUi, SubCategoryUi?, Boolean) -> Unit,
    onCreateOneOffHome: (String, String) -> Unit,
) {
    var isSheetOpen by rememberSaveable { mutableStateOf(false) }
    val selected = mainCategory?.takeIf { it.id != 0L }
    val mainName = selected?.fetchName()

    Surface(
        enabled = enabled,
        onClick = { isSheetOpen = true },
        modifier = modifier.sizeIn(minHeight = 68.dp),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (isError) BorderStroke(1.5.dp, MaterialTheme.colorScheme.error) else null,
    ) {
        Row(
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, start = 16.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = EditorThemeRes.strings.categoryComboTitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = when {
                        mainName == null -> EditorThemeRes.strings.categoryNotSelectedTitle
                        subCategory?.name == null -> mainName
                        else -> "$mainName › ${subCategory.name}"
                    },
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.6f),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (enabled && selected != null) {
                IconButton(
                    onClick = {
                        if (subCategory != null) onEditSubCategory(subCategory) else onEditCategory(selected)
                    },
                ) {
                    Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                }
            }
            if (enabled) {
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = EditorThemeRes.strings.chooseCategoryTitle,
                )
            }
        }
    }

    if (isSheetOpen) {
        CategoryComboSheet(
            allCategories = allCategories,
            oneOffHome = oneOffHome,
            onDismiss = { isSheetOpen = false },
            onManageCategories = onManageCategories,
            onCategoriesChange = onCategoriesChange,
            onCreateCategory = onCreateCategory,
            onCreateSubCategory = onCreateSubCategory,
            onOneOff = onOneOff,
            onCreateOneOffHome = onCreateOneOffHome,
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun CategoryComboSheet(
    allCategories: List<MainCategoryDetailsUi>,
    oneOffHome: OneOffHomeUi?,
    onDismiss: () -> Unit,
    onManageCategories: () -> Unit,
    onCategoriesChange: (MainCategoryUi, SubCategoryUi?) -> Unit,
    onCreateCategory: (String) -> Unit,
    onCreateSubCategory: (String, MainCategoryUi) -> Unit,
    onOneOff: (String, MainCategoryUi, SubCategoryUi?, Boolean) -> Unit,
    onCreateOneOffHome: (String, String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var step by rememberSaveable { mutableStateOf(PickerStep.SEARCH) }
    val focusRequester = remember { FocusRequester() }
    val strings = EditorThemeRes.strings

    // Category 0 is the "nothing selected" placeholder.
    val categories = allCategories.filter { it.mainCategory.id != 0L }
    val combos = categories.flatMap { details ->
        val main = details.mainCategory
        val mainName = main.fetchName().orEmpty()
        listOf(CategoryCombo(main.id, null, mainName, null)) + details.subCategories
            .filter { it.id != 0L && it.name != null }
            .map { CategoryCombo(main.id, it.id, mainName, it.name) }
    }
    val text = query.trim()
    val name = text.take(Constants.Text.MAX_LENGTH).trim()

    fun find(combo: CategoryCombo): Pair<MainCategoryUi, SubCategoryUi?> {
        val details = categories.first { it.mainCategory.id == combo.mainCategoryId }
        return details.mainCategory to details.subCategories.find { it.id == combo.subCategoryId }
    }

    fun finish(action: () -> Unit) {
        action()
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(modifier = Modifier.fillMaxHeight(0.9f).imePadding()) {
            when (step) {
                PickerStep.SEARCH -> {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .focusRequester(focusRequester),
                        value = query,
                        onValueChange = { query = it.take(Constants.Text.MAX_NOTE_LENGTH) },
                        placeholder = { Text(strings.categoryComboSearchHint) },
                        singleLine = true,
                    )
                    LaunchedEffect(Unit) { focusRequester.requestFocus() }

                    LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                        items(combos.search(query)) { combo ->
                            PickerRow(title = combo.label) {
                                val (main, sub) = find(combo)
                                finish { onCategoriesChange(main, sub) }
                            }
                        }
                        item { HorizontalDivider() }
                        if (name.isNotEmpty()) {
                            val existing = combos.find {
                                it.subName == null && it.mainName.equals(name, ignoreCase = true)
                            }
                            if (existing == null) {
                                item {
                                    PickerRow(
                                        title = strings.newCategoryFormat.format(name),
                                        icon = Icons.Outlined.Add,
                                    ) {
                                        finish { onCreateCategory(name) }
                                    }
                                }
                            }
                            if (categories.isNotEmpty()) {
                                item {
                                    PickerRow(
                                        title = strings.newSubCategoryFormat.format(name),
                                        icon = Icons.Outlined.Add,
                                    ) {
                                        step = PickerStep.CHOOSE_PARENT
                                    }
                                }
                            }
                        }
                        item {
                            val home = oneOffHome?.resolve(categories)
                            PickerRow(
                                title = if (text.isEmpty()) {
                                    strings.oneOffTitle
                                } else {
                                    strings.oneOffFormat.format(text)
                                },
                                icon = Icons.Outlined.Star,
                            ) {
                                if (home == null) {
                                    step = PickerStep.CHOOSE_HOME
                                } else {
                                    finish { onOneOff(text, home.first, home.second, false) }
                                }
                            }
                        }
                        item {
                            PickerRow(
                                title = strings.manageCategoriesTitle,
                                icon = Icons.Outlined.Settings,
                            ) {
                                finish(onManageCategories)
                            }
                        }
                    }
                }
                PickerStep.CHOOSE_PARENT -> {
                    PickerHeader(strings.chooseParentFormat.format(name))
                    LazyColumn {
                        items(categories) { details ->
                            val main = details.mainCategory
                            PickerRow(title = main.fetchName().orEmpty()) {
                                val existing = details.subCategories.find {
                                    it.name.equals(name, ignoreCase = true)
                                }
                                finish {
                                    if (existing != null) {
                                        onCategoriesChange(main, existing)
                                    } else {
                                        onCreateSubCategory(name, main)
                                    }
                                }
                            }
                        }
                    }
                }
                PickerStep.CHOOSE_HOME -> {
                    PickerHeader(strings.chooseOneOffHomeTitle)
                    val miscName = strings.miscCategoryName
                    LazyColumn {
                        if (combos.none { it.subName == null && it.mainName.equals(miscName, true) }) {
                            item {
                                PickerRow(
                                    title = strings.newCategoryFormat.format(miscName),
                                    icon = Icons.Outlined.Add,
                                ) {
                                    finish { onCreateOneOffHome(text, miscName) }
                                }
                            }
                        }
                        items(combos) { combo ->
                            PickerRow(title = combo.label) {
                                val (main, sub) = find(combo)
                                finish { onOneOff(text, main, sub, true) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerHeader(title: String) {
    Text(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        text = title,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun PickerRow(
    title: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(title) },
        leadingContent = icon?.let { { Icon(imageVector = it, contentDescription = null) } },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
