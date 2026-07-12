package com.krishifarms.mobile

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.krishifarms.mobile.core.locale.LocalePreferences
import com.krishifarms.mobile.core.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class KrishiFarmsApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var localePreferences: LocalePreferences

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        localePreferences.applyStoredOrDefaultBlocking()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
