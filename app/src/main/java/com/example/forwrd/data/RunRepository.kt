package com.example.forwrd.data

import kotlinx.coroutines.flow.Flow

interface RunRepository {
    suspend fun insertRun(run: RunEntity) : Long
    suspend fun insertRoutes(routes: List<RouteEntity>)

    suspend fun saveGoal(goal: GoalEntity)

    fun getGoal (userId: String): Flow<GoalEntity?>
    fun getAllRuns(userId: String) : Flow<List<RunEntity>>
    fun getRun(runId: Int, userId: String): Flow<RunEntity?>
    fun getRoutes(runId: Int, userId: String): Flow<List<RouteEntity>>
    suspend fun deleteRun (run: RunEntity)
}