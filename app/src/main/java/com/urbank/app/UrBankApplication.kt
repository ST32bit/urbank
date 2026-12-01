package com.urbank.app

import android.app.Application
import com.urbank.app.di.AppContainer
import com.urbank.app.di.DefaultAppContainer

open class UrBankApplication : Application() {

    open val container: AppContainer by lazy {
        DefaultAppContainer(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
