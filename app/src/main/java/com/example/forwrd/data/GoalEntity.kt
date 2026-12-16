package com.example.forwrd.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey
    val userId: String,
    val distanceMiles: Double = 10.0,
    val period: String = "weekly"
)