package com.example.forwrd

import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import com.example.forwrd.ui.viewmodel.calculatePace
import org.junit.Test
import org.junit.Assert.*

class RunCalculationsTest {
    @Test
    fun distanceConversion_isCorrect() {
        assertEquals(1.0, calculateDistanceMiles(1609.344), 0.001)
    }

    @Test
    fun averagePace_isCorrect() {
        assertEquals(600L, calculatePace(300L, 0.5))
    }

    @Test
    fun zeroDistance_returnsZero() {
        assertEquals(0L, calculatePace(300L, 0.0))
    }
}