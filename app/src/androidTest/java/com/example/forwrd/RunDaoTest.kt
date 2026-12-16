package com.example.forwrd

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.forwrd.data.ForwrdDatabase
import com.example.forwrd.data.GoalEntity
import com.example.forwrd.data.RouteEntity
import com.example.forwrd.data.RunDao
import com.example.forwrd.data.RunEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Before

class RunDaoTest {
    private lateinit var database: ForwrdDatabase
    private lateinit var runDao: RunDao

    //runs before every test
    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            ForwrdDatabase::class.java
        ).build()
        runDao = database.runDao()
    }

    //closes DB after every test
    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertRun_isCorrect() {
        runBlocking {
            val run = RunEntity(
                userId = "test_user",
                startTimeStamp = 1000L,
                elapsedSeconds = 600L,
                distanceMeters = 1609.344
            )

            val runId = runDao.insertRun(run).toInt()
            val savedRun = runDao.getRun(runId, "test_user").first()
            assertEquals(run.copy(id = runId), savedRun)
        }
    }

    @Test
    fun insertRoutes_isCorrect() {
        runBlocking {
            val run = RunEntity(
                userId = "test_user",
                startTimeStamp = 1000L,
                elapsedSeconds = 600L,
                distanceMeters = 1609.344
            )
            val runId = runDao.insertRun(run).toInt()

            val routes = listOf(RouteEntity(
                runId = runId,
                latitude = 40.5810,
                longitude = -74.1500,
                timestamp = 1000L,
                segment = 0
            ), RouteEntity
            (runId = runId,
                    latitude = 40.5812,
                    longitude = -74.1502,
                    timestamp = 2000L,
                    segment = 1)
            )
            runDao.insertRoutes(routes)
            val savedRoutes = runDao.getRoutes(runId, "test_user").first()

            assertEquals(2, savedRoutes.size)
            assertEquals(runId, savedRoutes[0].runId)
            assertEquals(runId, savedRoutes[1].runId)
            assertEquals(routes[0].latitude, savedRoutes[0].latitude, 0.0001)
            assertEquals(routes[1].latitude, savedRoutes[1].latitude, 0.0001)
            assertEquals(0, savedRoutes[0].segment)
            assertEquals(1, savedRoutes[1].segment)


        }
    }

    @Test
    fun getAllRuns_filteredByUser() {
        runBlocking {
            val run1 = RunEntity(
                userId = "user1",
                startTimeStamp = 2000L,
                elapsedSeconds = 100L,
                distanceMeters = 15.3
            )

            val run2 = RunEntity(
                userId = "user2",
                startTimeStamp = 1500L,
                elapsedSeconds = 1200L,
                distanceMeters = 1500.3
            )

            runDao.insertRun(run1)
            runDao.insertRun(run2)

            val savedRuns = runDao.getAllRuns("user1").first()

            assertEquals(1, savedRuns.size)
            assertEquals("user1", savedRuns[0].userId)
        }
    }

    @Test
    fun getRoutes_filteredByRun() {
        runBlocking {
            val run = RunEntity(
                userId = "user1",
                startTimeStamp = 2000L,
                elapsedSeconds = 100L,
                distanceMeters = 15.3
            )
            val runId1 = runDao.insertRun(run).toInt()
            val runId2 = runDao.insertRun(run).toInt()

            val routes = listOf(
                RouteEntity(
                    runId = runId1,
                    latitude = 40.5810,
                    longitude = -74.1500,
                    timestamp = 1000L,
                ), RouteEntity
                    (
                    runId = runId2,
                    latitude = 40.5812,
                    longitude = -74.1502,
                    timestamp = 2000L,
                )
            )

            runDao.insertRoutes(routes)

            val savedRoutes = runDao.getRoutes(runId1, "user1").first()
            val otherRoutes = runDao.getRoutes(runId1, "user2").first()

            assertEquals(1, savedRoutes.size)
            assertEquals(runId1, savedRoutes[0].runId)
            assertEquals(0, otherRoutes.size)

        }
    }

    @Test
    fun insertGoalTest() = runBlocking {
        val goal = GoalEntity(
            userId = "test_user",
            distanceMiles = 15.0,
            period = "weekly"
        )
        runDao.saveGoal(goal)
        val savedGoal = runDao.getGoal("test_user").first()
        assertEquals(goal, savedGoal)
    }

    @Test
    fun updateGoal() = runBlocking {
        val goal = GoalEntity(
            userId = "test_user",
            distanceMiles = 10.0,
            period = "weekly"
        )

        runDao.saveGoal(goal)
        val updatedGoal = goal.copy(
            distanceMiles = 40.0,
            period = "monthly"
        )
        runDao.saveGoal(updatedGoal)
        val savedGoal = runDao.getGoal("test_user").first()
        assertEquals(updatedGoal, savedGoal)
    }

    @Test
    fun userSpecificGoalTest() = runBlocking {
        val goal1 = GoalEntity(
            userId = "user1",
            distanceMiles = 10.0,
            period = "weekly"
        )

        val goal2 = GoalEntity(
            userId = "user2",
            distanceMiles = 30.0,
            period = "monthly"
        )

        runDao.saveGoal(goal1)
        runDao.saveGoal(goal2)

        val savedGoal1 = runDao.getGoal("user1").first()
        val savedGoal2 = runDao.getGoal("user2").first()

        assertEquals(goal1, savedGoal1)
        assertEquals(goal2, savedGoal2)
    }

}