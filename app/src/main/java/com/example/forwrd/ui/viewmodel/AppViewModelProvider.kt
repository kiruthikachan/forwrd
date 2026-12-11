package com.example.forwrd.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.forwrd.ForwrdApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val application = this [APPLICATION_KEY] as ForwrdApplication
            RunViewModel(application.container.runRepository)
        }
    }
}