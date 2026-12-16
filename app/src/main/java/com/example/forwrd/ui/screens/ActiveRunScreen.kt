package com.example.forwrd.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forwrd.data.Routes
import com.example.forwrd.location.LocationTracker
import com.example.forwrd.ui.theme.DarkGreen
import com.example.forwrd.ui.theme.ForwrdTheme
import com.example.forwrd.ui.theme.MintGreen
import com.example.forwrd.ui.theme.MutedGreen
import com.example.forwrd.ui.theme.OffWhite
import com.example.forwrd.ui.theme.Orange
import com.example.forwrd.ui.theme.SageGreen
import com.example.forwrd.ui.viewmodel.AppViewModelProvider
import com.example.forwrd.ui.viewmodel.RunUiState
import com.example.forwrd.ui.viewmodel.RunViewModel
import com.example.forwrd.ui.viewmodel.calculatePace
import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import io.github.dellisd.spatialk.geojson.Position
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import io.github.dellisd.spatialk.geojson.Point
import org.maplibre.compose.layers.LineLayer
import io.github.dellisd.spatialk.geojson.LineString
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ActiveRunScreen(onFinishClicked: () -> Unit = {}, runViewModel: RunViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val runUiState by runViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var showFinishDialogue by remember { mutableStateOf(false) }
    var wasPaused by remember {mutableStateOf(false)}

    val context = LocalContext.current

    val locationTracker = remember {
        LocationTracker(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissions -> if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            runViewModel.startRun()
        } else {
            onFinishClicked()
    }
    }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            runViewModel.startRun()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    DisposableEffect(runUiState.isRunning, runUiState.isPaused) {
        if (runUiState.isRunning && !runUiState.isPaused) {
            locationTracker.startTracking { location ->
                Log.d("RunLocation", "Latitude: ${location.latitude}")
                Log.d("RunLocation", "Longitude: ${location.longitude}")
                runViewModel.updateLocation(location)
                Log.d("RunLocation", "Routes: ${runViewModel.uiState.value.routes.size}")
            }
        }

        onDispose {
            locationTracker.stopTracking()
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        RunHeader()
        Spacer(modifier = Modifier.height(24.dp))
        RunMap(routes = runUiState.routes)
        Spacer(modifier = Modifier.height(24.dp))
        RunMetrics(runUiState = runUiState)
        Spacer(modifier = Modifier.height(40.dp))
        RunControls(isPaused = runUiState.isPaused,
            onPauseClicked = {if (runUiState.isPaused) {
                runViewModel.resumeRun()}
                             else {runViewModel.pauseRun()}},
        onFinishClicked= {wasPaused = runUiState.isPaused
            runViewModel.pauseRun()
            showFinishDialogue = true})
    }
    if (showFinishDialogue) {
        AlertDialog(onDismissRequest = {showFinishDialogue = false
                                       if (!wasPaused) {
                                           runViewModel.resumeRun()
                                       }},
            containerColor = MintGreen,
            titleContentColor = DarkGreen,
            textContentColor = DarkGreen,
            shape = RoundedCornerShape(12.dp),
            title = {Text("finish run?")},
            text = {
                Text("are you sure you want to finish your current run?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialogue = false
                        runViewModel.finishRun()

                        coroutineScope.launch {
                            val userId = FirebaseAuth.getInstance().currentUser?.uid

                            if (userId != null) {
                                runViewModel.saveRun(userId)
                                onFinishClicked()
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = DarkGreen
                    )
                ) {
                    Text("finish")
                }
            },
            dismissButton = {
                TextButton(onClick = {showFinishDialogue = false
                if (!wasPaused) {
                    runViewModel.resumeRun()
                }}) {
                    Text(
                        text = "cancel",
                        color = DarkGreen
                    )
                }
            })
    }
}

@Composable
fun RunHeader() {
    Column() {
        Text(text = "forwrd",
            fontSize = 24.sp,
            color = OffWhite
        )
    }
}

//maplibre implementation from:
//https://medium.com/@joy458963214/a-practical-guide-to-maplibre-compose-94a8cb6f79c4
@Composable
fun RunMap (routes: List<Routes>) {
    val cameraState = rememberCameraState()
    val currentLocation = routes.lastOrNull()

    LaunchedEffect(currentLocation) {
        if (currentLocation != null) {
            cameraState.position = CameraPosition(
                target = Position(
                    longitude = currentLocation.longitude,
                    latitude = currentLocation.latitude
                ),
                zoom = 18.0
            )
        }
    }
    MaplibreMap (
        modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(6.dp)),
            baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        cameraState = cameraState) {

        val segments = routes.groupBy { it.segment }
        for ((segment, points) in segments) {
            if (points.size >= 2) {
                val positions = mutableListOf<Position>()
                for (point in points) {
                    positions.add(
                        Position(
                            longitude = point.longitude,
                            latitude = point.latitude
                        )
                    )
                }

                val routeSource = rememberGeoJsonSource(
                    data = GeoJsonData.Features(
                        LineString(positions)
                    )
                )

                LineLayer(
                    id = "route-$segment",
                    source = routeSource,
                    color = const(DarkGreen),
                    width = const(4.dp)
                )
            }
        }

        if (currentLocation != null) {
            val dotSource = rememberGeoJsonSource(
                data = GeoJsonData.Features(
                    Point(Position(longitude = currentLocation.longitude,
                        latitude = currentLocation.latitude))
                )
            )
            CircleLayer(
                id = "current-location",
                source = dotSource,
                color = const(DarkGreen),
                radius = const(8.dp)
            )
        }
    }

//    Box(modifier = Modifier.fillMaxWidth().height(320.dp).background(color = MintGreen, shape = RoundedCornerShape(6.dp)),
//        contentAlignment = Alignment.Center)
//    {
//        //replace with visual map later
//        Text(text = " [ map / GPS route ]",
//            color = DarkGreen,
//            fontSize = 14.sp)
//    }
}

@Composable
fun RunMetrics (runUiState: RunUiState) {
    val distanceMiles = calculateDistanceMiles(runUiState.distanceMeters)
    val minutes = runUiState.elapsedSeconds / 60
    val seconds = runUiState.elapsedSeconds % 60

    var pace = "--:-- / mi"
    if (distanceMiles > 0) {
        val paceSeconds = calculatePace(runUiState.elapsedSeconds, distanceMiles)
        val paceMinutes = paceSeconds / 60
        val remainingSeconds = paceSeconds % 60
        pace = String.format(Locale.US, "%02d:%02d / mi", paceMinutes, remainingSeconds)
    }
    Column(modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = String.format(Locale.US, "%.2f mi", distanceMiles),
            fontSize = 40.sp,
            color = OffWhite
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = 35.dp, alignment = Alignment.CenterHorizontally)
        ) {
            Column(modifier = Modifier.width(140.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "time",
                    fontSize = 16.sp,
                    color = MutedGreen
                )
                Text(
                    String.format(Locale.US,"%02d:%02d", minutes, seconds),
                    fontSize = 28.sp,
                    color = OffWhite
                )
            }
                Column(modifier = Modifier.width(140.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "pace",
                        fontSize = 16.sp,
                        color = MutedGreen
                    )
                    Text(
                        text = pace,
                        fontSize = 28.sp,
                        color = OffWhite
                    )
            }
        }
    }
}

@Composable
fun RunControls (isPaused: Boolean, onPauseClicked: () -> Unit, onFinishClicked: () -> Unit) {
Row(modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(space = 35.dp,
        alignment = Alignment.CenterHorizontally)) {
    Button(onClick = onPauseClicked, modifier = Modifier.width(140.dp).height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = DarkGreen)) {
        Text(text = if (isPaused) "resume" else "pause",
            fontSize = 22.sp)
    }
    Button(onClick = onFinishClicked, modifier = Modifier.width(140.dp).height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = DarkGreen)) {
        Text(text = "finish",
            fontSize = 22.sp)
    }
}
}

@Preview(showBackground = true)
@Composable
fun ActiveRunScreenPreview () {
    ForwrdTheme {
        Surface(color = DarkGreen) {
            ActiveRunScreen()
        }
    }
}