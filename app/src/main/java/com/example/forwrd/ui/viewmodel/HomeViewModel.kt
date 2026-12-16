package com.example.forwrd.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forwrd.data.GoalEntity
import com.example.forwrd.data.RunRepository
import kotlinx.coroutines.launch

class HomeViewModel(
    private val runRepository: RunRepository
) : ViewModel() {

    fun getRuns(userId: String) =
        runRepository.getAllRuns(userId)

    fun getGoal(userId: String) = runRepository.getGoal(userId)

    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            runRepository.saveGoal(goal)
        }
    }
}