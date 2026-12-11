package com.example.forwrd.data

import android.content.Context

interface AppContainer {
    val runRepository: RunRepository

    //add weather repository here later
}

class DefaultAppContainer(private val context: Context): AppContainer {
    override val runRepository: RunRepository by lazy {
        OfflineRunRepository(ForwrdDatabase.getDatabase(context).runDao())
    }

    //weather api + repo setup later
}
