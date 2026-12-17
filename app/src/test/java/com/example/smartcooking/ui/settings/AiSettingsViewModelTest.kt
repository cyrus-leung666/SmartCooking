package com.example.smartcooking.ui.settings

import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.usecase.GetLlmSettingsUseCase
import com.example.smartcooking.domain.usecase.SaveLlmSettingsUseCase
import com.example.smartcooking.domain.usecase.TestLlmConnectionUseCase
import com.example.smartcooking.testutil.FakeLlmChatClient
import com.example.smartcooking.testutil.FakeLlmSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AiSettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val deepSeek = LLM_PROVIDER_PRESETS.first { it.name == "DeepSeek" }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        repo: FakeLlmSettingsRepository = FakeLlmSettingsRepository(),
        chat: FakeLlmChatClient = FakeLlmChatClient()
    ) = AiSettingsViewModel(
        getLlmSettingsUseCase = GetLlmSettingsUseCase(repo),
        saveLlmSettingsUseCase = SaveLlmSettingsUseCase(repo),
        testLlmConnectionUseCase = TestLlmConnectionUseCase(chat)
    )

    @Test
    fun `loads persisted settings on init`() = runTest(dispatcher) {
        val repo = FakeLlmSettingsRepository(
            LlmSettings("https://api.deepseek.com/v1", "sk-old", "deepseek-chat")
        )

        val vm = viewModel(repo)
        advanceUntilIdle()

        assertEquals("https://api.deepseek.com/v1", vm.uiState.value.baseUrl)
        assertEquals("sk-old", vm.uiState.value.apiKey)
        assertEquals("deepseek-chat", vm.uiState.value.model)
        assertTrue(vm.uiState.value.isConfigured)
    }

    @Test
    fun `apply preset fills base url and model without clearing api key`() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onApiKeyChange("sk-keep")
        vm.applyPreset(deepSeek)

        assertEquals(deepSeek.baseUrl, vm.uiState.value.baseUrl)
        assertEquals(deepSeek.defaultModel, vm.uiState.value.model)
        assertEquals("sk-keep", vm.uiState.value.apiKey)
    }

    @Test
    fun `save rejects cloud endpoint without api key`() = runTest(dispatcher) {
        val repo = FakeLlmSettingsRepository()
        val vm = viewModel(repo)
        advanceUntilIdle()

        vm.applyPreset(deepSeek)
        vm.save()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.saved)
        assertEquals(LlmSettings(), repo.settings.value)
    }

    @Test
    fun `save persists normalized settings`() = runTest(dispatcher) {
        val repo = FakeLlmSettingsRepository()
        val vm = viewModel(repo)
        advanceUntilIdle()

        vm.onBaseUrlChange("https://api.deepseek.com/v1/")
        vm.onApiKeyChange(" sk-test ")
        vm.onModelChange(" deepseek-chat ")
        vm.save()
        advanceUntilIdle()

        assertEquals(
            LlmSettings("https://api.deepseek.com/v1", "sk-test", "deepseek-chat"),
            repo.settings.value
        )
        assertTrue(vm.uiState.value.saved)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `test connection succeeds without saving`() = runTest(dispatcher) {
        val repo = FakeLlmSettingsRepository()
        val chat = FakeLlmChatClient(reply = "OK")
        val vm = viewModel(repo, chat)
        advanceUntilIdle()

        vm.applyPreset(deepSeek)
        vm.onApiKeyChange("sk-test")
        vm.testConnection()
        advanceUntilIdle()

        assertEquals(1, chat.calls)
        assertEquals("sk-test", chat.lastSettings?.apiKey)
        assertNotNull(vm.uiState.value.testResult)
        assertNull(vm.uiState.value.error)
        assertEquals(LlmSettings(), repo.settings.value)
    }

    @Test
    fun `test connection surfaces provider error message`() = runTest(dispatcher) {
        val chat = FakeLlmChatClient(error = IllegalStateException("Invalid API key (HTTP 401)"))
        val vm = viewModel(chat = chat)
        advanceUntilIdle()

        vm.applyPreset(deepSeek)
        vm.onApiKeyChange("sk-bad")
        vm.testConnection()
        advanceUntilIdle()

        assertEquals("Invalid API key (HTTP 401)", vm.uiState.value.error)
        assertNull(vm.uiState.value.testResult)
    }

    @Test
    fun `test connection allows local endpoint without api key`() = runTest(dispatcher) {
        val localPreset = LLM_PROVIDER_PRESETS.first { it.name.startsWith("Ollama") }
        val chat = FakeLlmChatClient(reply = "OK")
        val vm = viewModel(chat = chat)
        advanceUntilIdle()

        vm.applyPreset(localPreset)
        vm.testConnection()
        advanceUntilIdle()

        assertEquals(1, chat.calls)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `clear removes stored settings and resets the form`() = runTest(dispatcher) {
        val repo = FakeLlmSettingsRepository(
            LlmSettings("https://api.deepseek.com/v1", "sk-old", "deepseek-chat")
        )
        val vm = viewModel(repo)
        advanceUntilIdle()

        vm.clear()
        advanceUntilIdle()

        assertEquals(LlmSettings(), repo.settings.value)
        assertEquals("", vm.uiState.value.baseUrl)
        assertEquals("", vm.uiState.value.apiKey)
        assertEquals("", vm.uiState.value.model)
        assertFalse(vm.uiState.value.isConfigured)
        assertTrue(vm.uiState.value.saved)
    }
}
