package com.example.smartcooking.domain.usecase

import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.repository.LlmSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLlmSettingsUseCase @Inject constructor(
    private val llmSettingsRepository: LlmSettingsRepository
) {
    operator fun invoke(): Flow<LlmSettings> = llmSettingsRepository.getSettings()
}
