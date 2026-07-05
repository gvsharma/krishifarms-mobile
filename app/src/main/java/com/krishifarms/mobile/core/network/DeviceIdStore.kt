package com.krishifarms.mobile.core.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.deviceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "krishifarms_device_context",
)

@Singleton
class DeviceIdStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore = context.deviceDataStore
    @Volatile
    private var cachedId: String? = null

    fun getDeviceId(): String {
        cachedId?.let { return it }
        val id = runBlocking {
            val preferences = dataStore.data.first()
            preferences[KEY_DEVICE_ID] ?: UUID.randomUUID().toString().also { newId ->
                dataStore.edit { it[KEY_DEVICE_ID] = newId }
            }
        }
        cachedId = id
        return id
    }

    private companion object {
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")
    }
}
