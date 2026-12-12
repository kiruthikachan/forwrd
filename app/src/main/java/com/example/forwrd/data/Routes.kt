package com.example.forwrd.data

data class Routes(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    //sep sections of route when pausing + resuming
    val segment: Int = 0
)
