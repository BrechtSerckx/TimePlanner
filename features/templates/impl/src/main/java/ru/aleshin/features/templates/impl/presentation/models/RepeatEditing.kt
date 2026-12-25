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

import ru.aleshin.core.domain.entities.template.RepeatTime
import ru.aleshin.core.presentation.models.templates.TemplateUi

/**
 * A template which gains its first repeats starts repeating; one which already had some keeps
 * running or stays paused as it was.
 */
internal fun isRepeatEnabledAfterEdit(old: TemplateUi?, repeatTimes: List<RepeatTime>): Boolean {
    if (repeatTimes.isEmpty()) return false
    if (old == null || old.repeatTimes.isEmpty()) return true
    return old.repeatEnabled
}
