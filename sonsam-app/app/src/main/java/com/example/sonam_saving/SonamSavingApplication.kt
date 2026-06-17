package com.example.sonam_saving

import android.app.Application
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.push.SonsamMessagingService

class SonamSavingApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        SonsamMessagingService.ensureChannel(this)
    }
}
