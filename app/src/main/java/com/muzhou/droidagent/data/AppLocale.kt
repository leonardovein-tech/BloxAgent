package com.muzhou.droidagent.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * 界面语言。仅影响 UI 文案，不影响 Agent 提示词与模型行为。
 */
object AppLocale {
    const val SYSTEM = "system"
    const val CHINESE = "zh"
    const val ENGLISH = "en"

    private const val PREFS = "droidagent_locale"
    private const val KEY = "language"

    val supported: List<String> = listOf(SYSTEM, CHINESE, ENGLISH)

    fun current(context: Context): String {
        val value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, SYSTEM)
        return value?.takeIf { it in supported } ?: SYSTEM
    }

    fun save(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, language)
            .apply()
    }

    /** 在 Activity.attachBaseContext 中应用语言。 */
    fun wrap(base: Context): Context {
        val language = current(base)
        if (language == SYSTEM) return base
        val locale = Locale.forLanguageTag(language)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
