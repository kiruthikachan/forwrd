package com.example.forwrd.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forwrd.network.CurrentWeather
import com.example.forwrd.network.WeatherApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    var weather by mutableStateOf<CurrentWeather?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isError by mutableStateOf(false)
        private set

    fun getWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            isLoading = true
            isError = false

            try {
                val response = WeatherApi.retrofitService
                    .getWeather(latitude, longitude)

                weather = response.current

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isError = true
            } finally {
                isLoading = false
            }
        }
    }
}