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
package ru.aleshin.features.settings.impl.presentation.ui.settings.store

import ru.aleshin.features.settings.impl.domain.interactors.CategoriesInteractor
import ru.aleshin.core.presentation.models.categories.OneOffHomeUi
import ru.aleshin.core.presentation.mappers.mapToUi
import ru.aleshin.core.domain.entities.categories.OneOffHome
import kotlinx.coroutines.flow.flow
import ru.aleshin.core.utils.architecture.store.work.ActionResult
import ru.aleshin.core.utils.architecture.store.work.EffectResult
import ru.aleshin.core.utils.architecture.store.work.FlowWorkProcessor
import ru.aleshin.core.utils.architecture.store.work.WorkCommand
import ru.aleshin.core.utils.functional.collectAndHandle
import ru.aleshin.core.utils.functional.handle
import ru.aleshin.features.settings.impl.domain.interactors.SettingsInteractor
import ru.aleshin.features.settings.impl.presentation.mappers.mapToDomain
import ru.aleshin.features.settings.impl.presentation.mappers.mapToUi
import ru.aleshin.features.settings.impl.presentation.models.TasksSettingsUi
import ru.aleshin.features.settings.impl.presentation.models.ThemeSettingsUi
import ru.aleshin.features.settings.impl.presentation.ui.settings.contract.SettingsAction
import ru.aleshin.features.settings.impl.presentation.ui.settings.contract.SettingsEffect
import ru.aleshin.features.settings.impl.presentation.ui.settings.contract.SettingsOutput
import javax.inject.Inject

/**
 * @author Stanislav Aleshin on 17.02.2023.
 */
internal interface SettingsWorkProcessor :
    FlowWorkProcessor<SettingsWorkCommand, SettingsAction, SettingsEffect, SettingsOutput> {

    class Base @Inject constructor(
        private val settingsInteractor: SettingsInteractor,
        private val categoriesInteractor: CategoriesInteractor,
    ) : SettingsWorkProcessor {

        override suspend fun work(command: SettingsWorkCommand) = when (command) {
            is SettingsWorkCommand.LoadAllSettings -> loadAllSettingsWork()
            is SettingsWorkCommand.UpdateThemeSettings -> updateThemeSettingsWork(command.settings)
            is SettingsWorkCommand.UpdateTasksSettings -> updateTasksSettingsWork(command.settings)
            is SettingsWorkCommand.ResetSettings -> resetSettingsWork()
            is SettingsWorkCommand.LoadAutoUnlink -> loadAutoUnlinkWork()
            is SettingsWorkCommand.UpdateAutoUnlink -> updateAutoUnlinkWork(command.enabled)
            is SettingsWorkCommand.LoadCategories -> loadCategoriesWork()
            is SettingsWorkCommand.UpdateOneOffHome -> updateOneOffHomeWork(command.home)
        }

        private fun loadAllSettingsWork() = flow {
            settingsInteractor.fetchAllSettings().collectAndHandle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) },
                onRightAction = { emit(ActionResult(SettingsAction.ChangeAllSettings(it.mapToUi()))) }
            )
        }

        private fun updateThemeSettingsWork(settings: ThemeSettingsUi) = flow {
            settingsInteractor.updateThemeSettings(settings.mapToDomain()).handle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) }
            )
        }

        private fun updateTasksSettingsWork(settings: TasksSettingsUi) = flow {
            settingsInteractor.updateTasksSettings(settings.mapToDomain()).handle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) }
            )
        }

        private fun loadAutoUnlinkWork() = flow {
            settingsInteractor.fetchAutoUnlinkTemplates().collectAndHandle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) },
                onRightAction = { emit(ActionResult(SettingsAction.ChangeAutoUnlinkTemplates(it))) },
            )
        }

        private fun updateAutoUnlinkWork(enabled: Boolean) = flow {
            settingsInteractor.updateAutoUnlinkTemplates(enabled).handle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) }
            )
        }

        private fun loadCategoriesWork() = flow {
            categoriesInteractor.fetchCategoriesWithOneOffHome().collectAndHandle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) },
                onRightAction = { (categories, home) ->
                    val action = SettingsAction.ChangeCategories(
                        categories = categories.map { it.mapToUi() },
                        oneOffHome = home?.let { OneOffHomeUi(it.mainCategoryId, it.subCategoryId) },
                    )
                    emit(ActionResult(action))
                }
            )
        }

        private fun updateOneOffHomeWork(home: OneOffHomeUi) = flow {
            val domainHome = OneOffHome(home.mainCategoryId, home.subCategoryId)
            categoriesInteractor.updateOneOffHome(domainHome).handle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) }
            )
        }

        private fun resetSettingsWork() = flow {
            settingsInteractor.resetAllSettings().handle(
                onLeftAction = { emit(EffectResult(SettingsEffect.ShowError(it))) }
            )
        }
    }
}

internal sealed class SettingsWorkCommand : WorkCommand {
    data object LoadAllSettings : SettingsWorkCommand()
    data object ResetSettings : SettingsWorkCommand()
    data object LoadAutoUnlink : SettingsWorkCommand()
    data class UpdateAutoUnlink(val enabled: Boolean) : SettingsWorkCommand()
    data object LoadCategories : SettingsWorkCommand()
    data class UpdateOneOffHome(val home: OneOffHomeUi) : SettingsWorkCommand()
    data class UpdateThemeSettings(val settings: ThemeSettingsUi) : SettingsWorkCommand()
    data class UpdateTasksSettings(val settings: TasksSettingsUi) : SettingsWorkCommand()
}
