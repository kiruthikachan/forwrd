package com.example.forwrd.ui.viewmodel
import com.example.forwrd.data.Routes
data class RunUiState (
    val distanceMeters: Double = 0.0,
    val elapsedSeconds: Long = 0L,
    val startTimestamp: Long = 0L,
    val isPaused: Boolean = false,
    val isRunning: Boolean = false,
    val routes: List<Routes> = emptyList()
)