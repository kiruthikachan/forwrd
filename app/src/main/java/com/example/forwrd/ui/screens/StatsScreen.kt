package com.example.forwrd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forwrd.ui.theme.*
import com.example.forwrd.ui.viewmodel.AppViewModelProvider
import com.example.forwrd.ui.viewmodel.StatsViewModel
import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import java.util.Calendar
import java.util.Locale

@Composable
fun StatsScreen(
    userId: String,
    statsViewModel: StatsViewModel =
        viewModel(factory = AppViewModelProvider.Factory)
) {
    val runsFlow = remember(userId, statsViewModel) {
        statsViewModel.getRuns(userId)
    }

    val runs by key(userId) {
        runsFlow.collectAsState(initial = emptyList())
    }

    val totalRuns = runs.size

    val totalDistance = calculateDistanceMiles(
        runs.sumOf { it.distanceMeters }
    )

    val totalSeconds = runs.sumOf {
        it.elapsedSeconds
    }

    val longestRun = calculateDistanceMiles(
        runs.maxOfOrNull { it.distanceMeters } ?: 0.0
    )

    val averagePace = if (totalDistance >= 0.01) {
        val paceSeconds =
            (totalSeconds / totalDistance).toLong()

        String.format(
            Locale.US,
            "%02d:%02d / mi",
            paceSeconds / 60,
            paceSeconds % 60
        )
    } else {
        "--:-- / mi"
    }

    val totalTime = String.format(
        Locale.US,
        "%dh %02dm",
        totalSeconds / 3600,
        (totalSeconds % 3600) / 60
    )

    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val startOfWeek = calendar.timeInMillis

    val weeklyDistance = calculateDistanceMiles(
        runs.filter {
            it.startTimeStamp >= startOfWeek &&
                    it.startTimeStamp <= System.currentTimeMillis()
        }.sumOf { it.distanceMeters }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "stats",
            fontSize = 28.sp,
            color = OffWhite
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "your running statistics",
            color = MutedGreen
        )

        Spacer(modifier = Modifier.height(24.dp))

        StatCard(
            label = "total distance",
            value = String.format(
                Locale.US, "%.2f mi", totalDistance
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            label = "total runs",
            value = totalRuns.toString()
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            label = "total time",
            value = totalTime
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            label = "average pace",
            value = averagePace
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            label = "longest run",
            value = String.format(
                Locale.US, "%.2f mi", longestRun
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            label = "this week",
            value = String.format(
                Locale.US, "%.2f mi", weeklyDistance
            )
        )
    }
}

@Composable
fun StatCard(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                SageGreen,
                RoundedCornerShape(6.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value,
            fontSize = 28.sp,
            color = DarkGreen
        )
    }
}