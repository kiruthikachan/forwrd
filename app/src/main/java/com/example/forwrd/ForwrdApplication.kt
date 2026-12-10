package com.example.forwrd

import android.app.Application
import com.example.forwrd.data.AppContainer
import com.example.forwrd.data.DefaultAppContainer

class ForwrdApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}