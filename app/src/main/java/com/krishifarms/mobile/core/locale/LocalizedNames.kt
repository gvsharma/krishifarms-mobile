package com.krishifarms.mobile.core.locale

import androidx.appcompat.app.AppCompatDelegate

/**
 * Picks Telugu catalog names (`name_te`) when the app locale is `te`.
 * Falls back to English [name] when Telugu is blank or missing.
 */
object LocalizedNames {
    fun isTelugu(): Boolean {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (tags.isBlank()) return false
        return tags.split(",").any { it.trim().startsWith(LocalePreferences.LOCALE_TE, ignoreCase = true) }
    }

    fun pick(name: String, nameTe: String?): String {
        val te = nameTe?.trim().orEmpty()
        return if (isTelugu() && te.isNotEmpty()) te else name
    }
}
