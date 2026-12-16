package com.example.forwrd.data

import kotlinx.coroutines.flow.Flow

class OfflineRunRepository(private val runDao: RunDao): RunRepository {
    override suspend fun insertRun(run: RunEntity) = runDao.insertRun(run)

    override suspend fun insertRoutes(routes: List<RouteEntity>) = runDao.insertRoutes(routes)

    override suspend fun saveGoal(goal: GoalEntity) = runDao.saveGoal(goal)

    override fun getGoal(userId: String): Flow<GoalEntity?> = runDao.getGoal(userId)

    override fun getAllRuns(userId: String) = runDao.getAllRuns(userId)

    override fun getRun(runId: Int, userId: String) = runDao.getRun(runId, userId)

    override fun getRoutes(runId: Int, userId: String) = runDao.getRoutes(runId, userId)

    override suspend fun deleteRun(run: RunEntity) = runDao.deleteRun(run)
}