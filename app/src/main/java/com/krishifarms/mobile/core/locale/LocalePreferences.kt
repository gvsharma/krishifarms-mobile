package com.krishifarms.mobile.core.locale

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.localeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "krishifarms_locale_preferences",
)

@Singleton
class LocalePreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore = context.localeDataStore

    val localeTag: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_LOCALE] ?: DEFAULT_LOCALE
    }

    suspend fun getLocaleTag(): String =
        dataStore.data.first()[KEY_LOCALE] ?: DEFAULT_LOCALE

    suspend fun setLocaleTag(tag: String) {
        val normalized = normalize(tag)
        dataStore.edit { preferences ->
            preferences[KEY_LOCALE] = normalized
        }
        applyToApp(normalized)
    }

    fun applyStoredOrDefaultBlocking() {
        val stored = runCatching {
            runBlocking { getLocaleTag() }
        }.getOrDefault(DEFAULT_LOCALE)
        applyToApp(stored)
    }

    fun applyToApp(tag: String) {
        val normalized = normalize(tag)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(normalized))
    }

    companion object {
        const val DEFAULT_LOCALE = "en"
        const val LOCALE_EN = "en"
        const val LOCALE_TE = "te"

        val KEY_LOCALE = stringPreferencesKey("app_locale")

        fun normalize(tag: String): String =
            when (tag.lowercase().take(2)) {
                LOCALE_TE -> LOCALE_TE
                else -> LOCALE_EN
            }
    }
}
