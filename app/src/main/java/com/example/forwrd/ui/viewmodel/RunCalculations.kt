package com.example.forwrd.ui.viewmodel

fun calculateDistanceMiles (distanceMeters: Double) : Double {
    return distanceMeters / 1609.344
}

fun calculatePace(elapsedSeconds: Long, distanceMiles: Double): Long {
    if (distanceMiles <= 0) {
        return 0L
    }
    return (elapsedSeconds/distanceMiles).toLong()
}