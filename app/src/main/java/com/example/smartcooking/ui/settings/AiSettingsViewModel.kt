package com.example.smartcooking.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.usecase.GetLlmSettingsUseCase
import com.example.smartcooking.domain.usecase.SaveLlmSettingsUseCase
import com.example.smartcooking.domain.usecase.TestLlmConnectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiSettingsUiState(
    val baseUrl: String = "",
    val apiKey: String = "",
    val model: String = "",
    val apiKeyVisible: Boolean = false,
    val testing: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val testResult: String? = null,
    val error: String? = null
) {
    val draftSettings: LlmSettings
        get() = LlmSettings(baseUrl = baseUrl, apiKey = apiKey, model = model)

    val isConfigured: Boolean
        get() = draftSettings.isConfigured
}

@HiltViewModel
class AiSettingsViewModel @Inject constructor(
    private val getLlmSettingsUseCase: GetLlmSettingsUseCase,
    private val saveLlmSettingsUseCase: SaveLlmSettingsUseCase,
    private val testLlmConnectionUseCase: TestLlmConnectionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiSettingsUiState())
    val uiState: StateFlow<AiSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val settings = getLlmSettingsUseCase().first()
                _uiState.update {
                    it.copy(
                        baseUrl = settings.baseUrl,
                        apiKey = settings.apiKey,
                        model = settings.model
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 读取失败时保留空表单，不阻塞用户重新填写
            }
        }
    }

    fun onBaseUrlChange(value: String) = updateDraft { it.copy(baseUrl = value) }
    fun onApiKeyChange(value: String) = updateDraft { it.copy(apiKey = value) }
    fun onModelChange(value: String) = updateDraft { it.copy(model = value) }

    fun toggleApiKeyVisibility() =
        _uiState.update { it.copy(apiKeyVisible = !it.apiKeyVisible) }

    fun applyPreset(preset: LlmProviderPreset) = updateDraft {
        it.copy(baseUrl = preset.baseUrl, model = preset.defaultModel)
    }

    private fun updateDraft(transform: (AiSettingsUiState) -> AiSettingsUiState) {
        _uiState.update { transform(it).copy(saved = false, testResult = null, error = null) }
    }

    fun save() {
        val settings = _uiState.value.draftSettings
        val validation = settings.validationError()
        if (validation != null) {
            _uiState.update { it.copy(error = validation, saved = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, testResult = null) }
            try {
                saveLlmSettingsUseCase(settings)
                _uiState.update { it.copy(saving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, error = e.message ?: "Failed to save settings") }
            }
        }
    }

    fun testConnection() {
        val settings = _uiState.value.draftSettings
        val validation = settings.validationError()
        if (validation != null) {
            _uiState.update { it.copy(error = validation, testResult = null) }
            return
        }
        if (!settings.isConfigured) {
            _uiState.update {
                it.copy(error = "Please enter a base URL, model name and API key", testResult = null)
            }
            return
        }
        if (_uiState.value.testing) return
        viewModelScope.launch {
            _uiState.update { it.copy(testing = true, error = null, testResult = null) }
            try {
                testLlmConnectionUseCase(settings)
                _uiState.update {
                    it.copy(testing = false, testResult = "Connection succeeded! Your model responded.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(testing = false, error = e.message ?: "Connection failed") }
            }
        }
    }

    fun clear() {
        if (_uiState.value.saving) return
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, testResult = null) }
            try {
                saveLlmSettingsUseCase(LlmSettings())
                _uiState.update {
                    it.copy(
                        baseUrl = "",
                        apiKey = "",
                        model = "",
                        apiKeyVisible = false,
                        saving = false,
                        saved = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, error = e.message ?: "Failed to clear settings") }
            }
        }
    }
}
