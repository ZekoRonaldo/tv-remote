package com.personal.samsungirremote

import android.app.Application
import com.personal.samsungirremote.data.AppContainer

class TvRemoteApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
