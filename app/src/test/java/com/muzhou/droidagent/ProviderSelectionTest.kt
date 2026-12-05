package com.muzhou.droidagent

import com.muzhou.droidagent.data.AppSettings
import com.muzhou.droidagent.data.ModelProvider
import com.muzhou.droidagent.data.activeModelName
import com.muzhou.droidagent.data.activeProvider
import com.muzhou.droidagent.data.normalizeActiveProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProviderSelectionTest {
    private val deepseek = ModelProvider(
        id = "deepseek",
        name = "Deepseek",
        baseUrl = "https://api.deepseek.com/v1",
        models = listOf("deepseek-chat", "deepseek-flash"),
    )
    private val emptyProvider = ModelProvider(
        id = "empty",
        name = "Empty",
        baseUrl = "https://api.example.com",
        models = emptyList(),
    )

    @Test
    fun disablingLastProviderClearsSelection() {
        val settings = AppSettings(
            providers = listOf(deepseek.copy(enabled = false)),
            activeProviderId = deepseek.id,
            activeModel = "deepseek-chat",
        )

        val normalized = settings.normalizeActiveProvider()

        assertNull(normalized.activeProvider())
        assertEquals("", normalized.activeProviderId)
        assertEquals("", normalized.activeModel)
        assertEquals("", normalized.activeModelName())
    }

    @Test
    fun zeroModelProviderDoesNotReusePreviousModel() {
        val settings = AppSettings(
            providers = listOf(deepseek.copy(enabled = false), emptyProvider),
            activeProviderId = emptyProvider.id,
            activeModel = "deepseek-chat",
        )

        assertEquals(emptyProvider, settings.activeProvider())
        assertEquals("", settings.activeModelName())
    }

    @Test
    fun enabledProviderWithModelsWinsOverEmptyActiveProvider() {
        val settings = AppSettings(
            providers = listOf(deepseek, emptyProvider),
            activeProviderId = emptyProvider.id,
            activeModel = "",
        )

        val normalized = settings.normalizeActiveProvider()

        assertEquals(deepseek.id, normalized.activeProviderId)
        assertEquals("deepseek-chat", normalized.activeModel)
        assertEquals("deepseek-chat", normalized.activeModelName())
    }

    @Test
    fun deletingAllProvidersClearsSelection() {
        val settings = AppSettings(
            providers = emptyList(),
            activeProviderId = deepseek.id,
            activeModel = "deepseek-chat",
            model = "deepseek-flash",
        )

        val normalized = settings.normalizeActiveProvider()

        assertEquals("", normalized.activeProviderId)
        assertEquals("", normalized.activeModel)
        assertEquals("", normalized.model)
        assertNull(normalized.activeProvider())
        assertEquals("", normalized.activeModelName())
    }
}
