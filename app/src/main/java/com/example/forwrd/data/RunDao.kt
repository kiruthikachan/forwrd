package com.example.forwrd.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Insert
    suspend fun insertRun(run: RunEntity) : Long

    @Insert
    suspend fun insertRoutes(routes: List<RouteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGoal(goal: GoalEntity)

    @Query("SELECT * FROM goals WHERE userId = :userId")
    fun getGoal(userId: String): Flow<GoalEntity?>

    @Query("SELECT * FROM runs WHERE userId = :userId ORDER BY startTimeStamp DESC")
    fun getAllRuns(userId: String) : Flow<List<RunEntity>>

    @Query("SELECT * FROM runs WHERE id = :runId AND userId = :userId")
    fun getRun (runId: Int, userId: String): Flow<RunEntity?>

    @Query("SELECT * FROM routes WHERE runId = :runId AND runId IN (SELECT id FROM runs WHERE userId = :userId) ORDER BY id ASC")
    fun getRoutes(runId: Int, userId: String): Flow<List<RouteEntity>>

    @Delete
    suspend fun deleteRun(run: RunEntity)
}