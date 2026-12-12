package com.example.forwrd.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.sql.Timestamp

@Entity(
    tableName = "routes",
    //linking each route pt to its corresp run
    foreignKeys = [ForeignKey(entity = RunEntity::class, parentColumns = ["id"], childColumns = ["runId"], onDelete = ForeignKey.CASCADE)],
    //speeding up queries for routes by runId
    indices = [Index("runId")]
)
data class RouteEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val runId: Int,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val segment: Int = 0
)