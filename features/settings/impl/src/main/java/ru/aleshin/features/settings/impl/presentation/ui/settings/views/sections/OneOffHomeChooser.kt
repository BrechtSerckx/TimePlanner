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
package ru.aleshin.features.settings.impl.presentation.ui.settings.views.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.aleshin.core.presentation.models.categories.MainCategoryDetailsUi
import ru.aleshin.core.presentation.models.categories.OneOffHomeUi
import ru.aleshin.features.settings.impl.presentation.theme.SettingsThemeRes

@Composable
internal fun OneOffHomeChooser(
    modifier: Modifier = Modifier,
    categories: List<MainCategoryDetailsUi>,
    oneOffHome: OneOffHomeUi?,
    onChangeOneOffHome: (OneOffHomeUi) -> Unit,
) {
    var isOpenDialog by rememberSaveable { mutableStateOf(false) }

    val options = categories.filter { it.mainCategory.id != 0L }.flatMap { details ->
        val main = details.mainCategory
        val mainName = main.fetchName().orEmpty()
        listOf(OneOffHomeUi(main.id) to mainName) + details.subCategories
            .filter { it.id != 0L && it.name != null }
            .map { OneOffHomeUi(main.id, it.id) to "$mainName › ${it.name}" }
    }
    val selected = options.find { it.first == oneOffHome }?.second

    Surface(
        onClick = { isOpenDialog = true },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = SettingsThemeRes.strings.oneOffHomeTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = selected ?: SettingsThemeRes.strings.oneOffHomeNotSet,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (isOpenDialog) {
        AlertDialog(
            onDismissRequest = { isOpenDialog = false },
            title = { Text(SettingsThemeRes.strings.oneOffHomeTitle) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(options) { (home, label) ->
                        ListItem(
                            modifier = Modifier.clickable {
                                onChangeOneOffHome(home)
                                isOpenDialog = false
                            },
                            headlineContent = { Text(label) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isOpenDialog = false }) {
                    Text(SettingsThemeRes.strings.oneOffHomeCancelTitle)
                }
            },
        )
    }
}
