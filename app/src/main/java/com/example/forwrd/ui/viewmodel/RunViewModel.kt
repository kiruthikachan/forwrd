package com.example.forwrd.ui.viewmodel

import android.location.Location
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RunViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RunUiState())
    val uiState: StateFlow<RunUiState> = _uiState.asStateFlow()

    //to keep track of coroutine
    private var timerJob: Job?=null
    private var startTime: Long = 0L
    private var accumulatedTime: Long = 0L
    private var previousLocation: Location? = null

    fun startRun () {
        if(_uiState.value.isRunning) return
        accumulatedTime = 0L
        previousLocation = null
        startTime = SystemClock.elapsedRealtime()
        _uiState.value = RunUiState(isRunning = true, startTimestamp = System.currentTimeMillis())
        startTimer()
    }

    fun pauseRun () {
        //no active running session, session alr paused
        if(!_uiState.value.isRunning || _uiState.value.isPaused) return
        //calc how much time passed since start + to accum. time
        accumulatedTime += SystemClock.elapsedRealtime() - startTime
        timerJob?.cancel()
        previousLocation = null
        _uiState.update { currentState -> currentState.copy(isPaused = true, elapsedSeconds = accumulatedTime/1000) }
    }

    fun resumeRun () {
        //exits if no active session or session not paused
        if(!_uiState.value.isRunning || !_uiState.value.isPaused) return
        startTime = SystemClock.elapsedRealtime()
        _uiState.update { currentState -> currentState.copy(isPaused = false) }
        startTimer()
    }

    fun finishRun () {
        if(!_uiState.value.isRunning) return
        if (!_uiState.value.isPaused) {
            updateElapsedTime()
        }
        timerJob?.cancel()
        _uiState.update { currentState -> currentState.copy(isPaused = false, isRunning = false) }
    }

    fun updateLocation(location: Location) {
        if (!_uiState.value.isRunning || _uiState.value.isPaused) {
            return
        }

        val previous = previousLocation

        if (previous != null) {
            val distance = previous.distanceTo(location).toDouble()

            _uiState.update { currentState ->
                currentState.copy(distanceMeters = currentState.distanceMeters + distance)
            }
        }
        previousLocation = location
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            //continue while session active and not paused
            while (_uiState.value.isRunning && !_uiState.value.isPaused) {
                updateElapsedTime()
                delay(1000)
            }
        }
    }

    private fun updateElapsedTime() {
        val elapsedTime = accumulatedTime + (SystemClock.elapsedRealtime() - startTime)
        _uiState.update { currentState -> currentState.copy(elapsedSeconds = elapsedTime / 1000) }
    }
}