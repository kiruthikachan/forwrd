package com.example.forwrd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forwrd.ui.theme.DarkGreen
import com.example.forwrd.ui.theme.ForwrdTheme
import com.example.forwrd.ui.theme.MediumGreen
import com.example.forwrd.ui.theme.MintGreen
import com.example.forwrd.ui.theme.MutedGreen
import com.example.forwrd.ui.theme.OffWhite
import com.example.forwrd.ui.theme.Orange
import com.example.forwrd.ui.theme.SageGreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forwrd.data.RunEntity
import com.example.forwrd.ui.viewmodel.HomeViewModel
import com.example.forwrd.ui.viewmodel.AppViewModelProvider
import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import com.example.forwrd.ui.viewmodel.calculatePace
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat

@Composable
fun HomeScreen(
    userId: String,
    onStartRunClicked: () -> Unit = {},
    homeViewModel: HomeViewModel =
        viewModel(factory = AppViewModelProvider.Factory)
) {
    val runsFlow = remember(userId, homeViewModel) {
        homeViewModel.getRuns(userId)
    }

    val runs by key(userId) {
        runsFlow.collectAsState(initial = emptyList())
    }

    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val startOfWeek = calendar.timeInMillis

    val weeklyRuns = runs.filter {
        it.startTimeStamp >= startOfWeek &&
                it.startTimeStamp <= System.currentTimeMillis()
    }

    val weeklyDistance = calculateDistanceMiles(
        weeklyRuns.sumOf { it.distanceMeters }
    )

    val recentRun = runs.maxByOrNull {
        it.startTimeStamp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        HomeHeader()

        Spacer(modifier = Modifier.height(16.dp))

        WeatherCard()

        Spacer(modifier = Modifier.height(24.dp))

        WeeklyProgress(
            weeklyDistance = weeklyDistance,
            onStartRunClicked = onStartRunClicked
        )

        Spacer(modifier = Modifier.height(24.dp))

        RecentRun(run = recentRun)
    }
}
@Composable
fun HomeHeader() {
    Column() {
        Text(text = "forwrd",
            fontSize = 24.sp,
            color = OffWhite
        )
        //placeholder
        Text(text = "good afternoon",
            fontSize = 14.sp,
            color = MutedGreen
        )
    }
}

@Composable
fun WeatherCard() {
    Column(modifier = Modifier.fillMaxWidth().background(MintGreen, shape = RoundedCornerShape(6.dp)).padding(16.dp))
    {
        //placeholder
        Text(text = "72°F · cloudy",
            fontSize = 20.sp,
            color = DarkGreen)
        //placeholder
        Text(text = "good running weather",
            fontSize = 14.sp,
            color = MediumGreen)
    }
}

@Composable
fun WeeklyProgress(
    weeklyDistance: Double,
    onStartRunClicked: () -> Unit
) {
    val weeklyGoal = 10.0

    val progress = (weeklyDistance / weeklyGoal)
        .toFloat()
        .coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "this week",
            fontSize = 18.sp,
            color = MutedGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%.2f mi",
                    weeklyDistance
                ),
                fontSize = 32.sp,
                color = MutedGreen
            )

            Text(
                text = "of 10 mi",
                fontSize = 18.sp,
                color = MutedGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.60f)
                    .height(8.dp),
                color = Orange,
                trackColor = SageGreen,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = onStartRunClicked) {
                Text(
                    "start run",
                    fontSize = 16.sp
                )
            }
        }
    }
}
@Composable
fun RecentRun(run: RunEntity?) {
    Text(
        text = "recent run",
        fontSize = 16.sp,
        color = OffWhite
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (run == null) {
        Text("No runs yet", color = MutedGreen)
        return
    }

    val distance = calculateDistanceMiles(run.distanceMeters)

    val date = SimpleDateFormat(
        "MMMM d",
        Locale.US
    ).format(Date(run.startTimeStamp))

    val duration = String.format(
        Locale.US,
        "%02d:%02d",
        run.elapsedSeconds / 60,
        run.elapsedSeconds % 60
    )

    val formattedPace = if (distance >= 0.01) {
        val pace = calculatePace(run.elapsedSeconds, distance)

        String.format(
            Locale.US,
            "%02d:%02d / mi",
            pace / 60,
            pace % 60
        )
    } else {
        "--:-- / mi"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SageGreen)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(date, color = DarkGreen)
            Text(duration, color = DarkGreen)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = String.format(Locale.US, "%.2f mi", distance),
                color = DarkGreen
            )

            Text(formattedPace, color = DarkGreen)
        }
    }
}
