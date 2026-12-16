package com.example.forwrd.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forwrd.data.GoalEntity
import com.example.forwrd.data.RunEntity
import com.example.forwrd.ui.theme.DarkGreen
import com.example.forwrd.ui.theme.MediumGreen
import com.example.forwrd.ui.theme.MintGreen
import com.example.forwrd.ui.theme.MutedGreen
import com.example.forwrd.ui.theme.OffWhite
import com.example.forwrd.ui.theme.Orange
import com.example.forwrd.ui.theme.SageGreen
import com.example.forwrd.ui.viewmodel.AppViewModelProvider
import com.example.forwrd.ui.viewmodel.HomeViewModel
import com.example.forwrd.ui.viewmodel.WeatherViewModel
import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import com.example.forwrd.ui.viewmodel.calculatePace
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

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

    val goalFlow = remember(userId, homeViewModel) {
        homeViewModel.getGoal(userId)
    }

    val savedGoal by key(userId) {
        goalFlow.collectAsState(initial = null)
    }

    val goal = savedGoal ?: GoalEntity(userId = userId)

    var showGoalDialog by remember(userId) {
        mutableStateOf(false)
    }

    val calendar = Calendar.getInstance().apply {
        if (goal.period == "monthly") {
            set(Calendar.DAY_OF_MONTH, 1)
        } else {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val startOfPeriod = calendar.timeInMillis
    val periodRuns = runs.filter {
        it.startTimeStamp >= startOfPeriod &&
                it.startTimeStamp <= System.currentTimeMillis()
    }

    val periodDistance = calculateDistanceMiles(
        periodRuns.sumOf { it.distanceMeters }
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

        GoalProgress(
            periodDistance = periodDistance,
            goal = goal,
            onStartRunClicked = onStartRunClicked,
            onEditGoalClicked = { showGoalDialog = true }
        )

        Spacer(modifier = Modifier.height(24.dp))

        RecentRun(run = recentRun)
    }

    if (showGoalDialog) {
        EditGoalDialog(
            goal = goal,
            onDismiss = { showGoalDialog = false },
            onSave = { updatedGoal ->
                homeViewModel.saveGoal(updatedGoal)
                showGoalDialog = false
            }
        )
    }
}

@Composable
fun HomeHeader() {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "good morning"
        hour < 18 -> "good afternoon"
        else -> "good evening"
    }
    Column {
        Text(
            text = "forwrd",
            fontSize = 24.sp,
            color = OffWhite
        )
        Text(
            text = greeting,
            fontSize = 14.sp,
            color = MutedGreen
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
fun WeatherCard(
    weatherViewModel: WeatherViewModel = viewModel()
) {
    val context = LocalContext.current

    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var locationMessage by remember {
        mutableStateOf("Getting location...")
    }

    fun getLocation() {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            locationMessage = "Getting location..."

            val request = CurrentLocationRequest.Builder()
                .setPriority(
                    Priority.PRIORITY_HIGH_ACCURACY
                )
                .setMaxUpdateAgeMillis(300000L)
                .setDurationMillis(15000L)
                .build()

            locationClient.getCurrentLocation(
                request,
                null
            ).addOnSuccessListener { location ->
                if (location != null) {
                    weatherViewModel.getWeather(
                        location.latitude,
                        location.longitude
                    )
                } else {
                    locationMessage = "Location unavailable"
                }
            }.addOnFailureListener {
                locationMessage = "Unable to get location"
            }
        } else {
            locationMessage = "Location permission denied"
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                getLocation()
            } else {
                locationMessage = "Location permission denied"
            }
        }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLocation()
        } else {
            permissionLauncher.launch(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    val weather = weatherViewModel.weather

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MintGreen,
                RoundedCornerShape(6.dp)
            )
            .padding(16.dp)
    ) {
        when {
            weatherViewModel.isLoading -> {
                Text(
                    "Loading weather...",
                    color = DarkGreen
                )
            }

            weatherViewModel.isError -> {
                Text(
                    "Unable to load weather",
                    color = DarkGreen
                )
            }

            weather != null -> {
                Text(
                    text = "${weather.temperature.roundToInt()}°F · " +
                            getWeatherDescription(weather.weatherCode),
                    fontSize = 20.sp,
                    color = DarkGreen
                )

                Text(
                    text = getRunningAdvice(
                        weather.temperature,
                        weather.weatherCode
                    ),
                    fontSize = 14.sp,
                    color = MediumGreen
                )

                Text(
                    text = "Weather by Open-Meteo",
                    fontSize = 10.sp,
                    color = MediumGreen
                )
            }

            else -> {
                Text(
                    locationMessage,
                    color = DarkGreen
                )
            }
        }
    }
}

@Composable
fun GoalProgress(
    periodDistance: Double,
    goal: GoalEntity,
    onStartRunClicked: () -> Unit,
    onEditGoalClicked: () -> Unit
) {
    val progress = (periodDistance / goal.distanceMiles)
        .toFloat()
        .coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (goal.period == "monthly") "this month"
                else "this week",
                fontSize = 18.sp,
                color = MutedGreen
            )

            TextButton(onClick = onEditGoalClicked) {
                Text(
                    text = "edit goal",
                    color = Orange
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%.2f mi",
                    periodDistance
                ),
                fontSize = 32.sp,
                color = MutedGreen
            )

            Text(
                text = "of ${goal.distanceMiles.toString().removeSuffix(".0")} mi",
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

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "clear"
        1 -> "mostly clear"
        2 -> "partly cloudy"
        3 -> "cloudy"
        45, 48 -> "foggy"
        51, 53, 55 -> "drizzle"
        56, 57 -> "freezing drizzle"
        61, 63, 65 -> "rain"
        66, 67 -> "freezing rain"
        71, 73, 75, 77 -> "snow"
        80, 81, 82 -> "rain showers"
        85, 86 -> "snow showers"
        95, 96, 99 -> "thunderstorm"
        else -> "unknown"
    }
}

fun getRunningAdvice(
    temperature: Double,
    weatherCode: Int
): String {
    return when {
        weatherCode in listOf(95, 96, 99) ->
            "avoid outdoor running"

        weatherCode in listOf(56, 57, 66, 67, 71, 73, 75, 77, 85, 86) ->
            "watch out for slippery surfaces"

        temperature >= 90 ->
            "consider running indoors"

        temperature <= 32 ->
            "dress warmly and watch for ice"

        weatherCode in listOf(61, 63, 65, 80, 81, 82) ->
            "bring rain gear"

        temperature >= 80 ->
            "stay hydrated"

        temperature < 50 ->
            "wear an extra layer"

        else ->
            "check conditions before your run"
    }
}

@Composable
fun EditGoalDialog(
    goal: GoalEntity,
    onDismiss: () -> Unit,
    onSave: (GoalEntity) -> Unit
) {
    var distance by remember {
        mutableStateOf(goal.distanceMiles.toString())
    }

    var period by remember {
        mutableStateOf(goal.period)
    }

    val targetDistance = distance.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MintGreen,
        titleContentColor = DarkGreen,
        shape = RoundedCornerShape(12.dp),
        title = { Text("edit goal") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = period == "weekly",
                        onClick = { period = "weekly" }
                    )
                    Text("weekly", color = DarkGreen)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = period == "monthly",
                        onClick = { period = "monthly" }
                    )
                    Text("monthly", color = DarkGreen)
                }
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("distance (mi)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkGreen,
                        unfocusedBorderColor = MediumGreen,
                        focusedLabelColor = DarkGreen,
                        unfocusedLabelColor = MediumGreen,
                        focusedTextColor = DarkGreen,
                        unfocusedTextColor = DarkGreen,
                        cursorColor = DarkGreen
                    )
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange,
                    contentColor = DarkGreen),
                enabled = targetDistance != null &&
                        targetDistance.isFinite() &&
                        targetDistance > 0,
                onClick = {
                    if (targetDistance != null) {
                        onSave(
                            goal.copy(
                                distanceMiles = targetDistance,
                                period = period
                            )
                        )
                    }
                }
            ) {
                Text("save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("cancel", color = DarkGreen)
            }
        }
    )
}