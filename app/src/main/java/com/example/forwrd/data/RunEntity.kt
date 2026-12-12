package com.example.forwrd.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runs")
data class RunEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val startTimeStamp: Long,
    val elapsedSeconds: Long,
    val distanceMeters: Double
)