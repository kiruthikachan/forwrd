package com.example.forwrd.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.forwrd.data.RunRepository

class HomeViewModel(
    private val runRepository: RunRepository
) : ViewModel() {

    fun getRuns(userId: String) =
        runRepository.getAllRuns(userId)
}