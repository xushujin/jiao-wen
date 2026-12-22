package com.jiaowen.app

import android.app.Application
import com.jiaowen.app.di.AppContainer

class JiaoWenApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
