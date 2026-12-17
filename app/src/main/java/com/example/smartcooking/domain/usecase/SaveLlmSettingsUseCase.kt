package com.example.smartcooking.domain.usecase

import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.repository.LlmSettingsRepository
import javax.inject.Inject

class SaveLlmSettingsUseCase @Inject constructor(
    private val llmSettingsRepository: LlmSettingsRepository
) {
    suspend operator fun invoke(settings: LlmSettings) {
        val error = settings.validationError()
        if (error != null) throw IllegalArgumentException(error)
        llmSettingsRepository.saveSettings(settings.normalized())
    }
}
