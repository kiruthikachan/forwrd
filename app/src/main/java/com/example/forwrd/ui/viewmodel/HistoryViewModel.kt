package com.example.forwrd.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forwrd.data.RunRepository
import com.example.forwrd.data.RunEntity
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val runRepository: RunRepository
) : ViewModel() {

    fun getRuns(userId: String) =
        runRepository.getAllRuns(userId)

    fun deleteRun(run: RunEntity) {
        viewModelScope.launch {
            runRepository.deleteRun(run)
        }
    }

    fun getRoutes(runId: Int, userId: String) =
        runRepository.getRoutes(runId, userId)
}