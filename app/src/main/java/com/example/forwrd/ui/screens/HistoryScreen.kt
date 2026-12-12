package com.example.forwrd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forwrd.data.RunEntity
import com.example.forwrd.ui.theme.*
import com.example.forwrd.ui.viewmodel.AppViewModelProvider
import com.example.forwrd.ui.viewmodel.HistoryViewModel
import com.example.forwrd.ui.viewmodel.calculateDistanceMiles
import com.example.forwrd.ui.viewmodel.calculatePace
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import com.example.forwrd.data.Routes

@Composable
fun HistoryScreen(
    userId: String,
    historyViewModel: HistoryViewModel =
        viewModel(factory = AppViewModelProvider.Factory)
) {
    val runsFlow = remember(userId, historyViewModel) {
        historyViewModel.getRuns(userId)
    }

    val runs by key(userId) {
        runsFlow.collectAsState(initial = emptyList())
    }

    var selectedRun by remember(userId) {
        mutableStateOf<RunEntity?>(null)
    }

    selectedRun?.let { run ->
        RunDetailsScreen(
            run = run,
            userId = userId,
            historyViewModel = historyViewModel,
            onBackClick = {
                selectedRun = null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "history",
            fontSize = 28.sp,
            color = OffWhite
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (runs.isEmpty()) {
            Text(
                text = "No runs yet",
                color = MutedGreen
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(runs, key = { it.id }) { run ->
                    RunHistoryCard(
                        run = run,
                        onRunClick = {
                            selectedRun = run
                        },
                        onDeleteClick = {
                            historyViewModel.deleteRun(run)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RunHistoryCard(
    run: RunEntity,
    onRunClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val distance = calculateDistanceMiles(run.distanceMeters)

    val date = SimpleDateFormat(
        "MMMM d, yyyy",
        Locale.US
    ).format(Date(run.startTimeStamp))

    val duration = String.format(
        Locale.US,
        "%02d:%02d",
        run.elapsedSeconds / 60,
        run.elapsedSeconds % 60
    )

    val formattedPace = if (distance >= 0.01) {
        val pace = calculatePace(
            run.elapsedSeconds,
            distance
        )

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
            .background(
                SageGreen,
                RoundedCornerShape(6.dp)
            )
            .clickable {
                onRunClick()
            }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(date, color = DarkGreen)
            Text(duration, color = DarkGreen)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%.2f mi",
                    distance
                ),
                color = DarkGreen,
                fontSize = 20.sp
            )

            Text(
                text = formattedPace,
                color = DarkGreen
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    showDeleteDialog = true
                }
            ) {
                Text(
                    text = "delete run",
                    color = Color(0xFF8B2525)
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = MintGreen,
            titleContentColor = DarkGreen,
            textContentColor = DarkGreen,
            title = {
                Text("delete run?")
            },
            text = {
                Text("Are you sure you want to delete this run? This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text(
                        text = "delete",
                        color = Color(0xFF8B2525)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("cancel", color = DarkGreen)
                }
            }
        )
    }
}
@Composable
fun RunDetailsScreen(
    run: RunEntity,
    userId: String,
    historyViewModel: HistoryViewModel,
    onBackClick: () -> Unit
) {
    val routesFlow = remember(run.id, userId) {
        historyViewModel.getRoutes(run.id, userId)
    }

    val savedRoutes by routesFlow.collectAsState(
        initial = emptyList()
    )

    val routes = savedRoutes.map {
        Routes(
            latitude = it.latitude,
            longitude = it.longitude,
            timestamp = it.timestamp,
            segment = it.segment
        )
    }

    BackHandler {
        onBackClick()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text(
                text = "← back to history",
                color = OffWhite
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "run details",
            fontSize = 28.sp,
            color = OffWhite
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (routes.isNotEmpty()) {
            RunMap(routes = routes)
        } else {
            Text(
                text = "No GPS route recorded",
                color = MutedGreen
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        RunHistoryCard(
            run = run,
            onRunClick = {},
            onDeleteClick = {
                historyViewModel.deleteRun(run)
                onBackClick()
            }
        )
    }
}