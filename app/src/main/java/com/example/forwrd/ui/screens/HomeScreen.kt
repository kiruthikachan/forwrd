package com.example.forwrd.ui.screens

import android.R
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

@Composable
fun HomeScreen(
    onStartRunClicked: () -> Unit = {}
) {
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

        WeeklyProgress(onStartRunClicked = onStartRunClicked)

        Spacer(modifier = Modifier.height(24.dp))

        RecentRun()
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
fun WeeklyProgress(onStartRunClicked: () -> Unit) {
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
                text = "8.4 mi",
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
                progress = { 0.84f },
                modifier = Modifier.fillMaxWidth(0.60f).height(8.dp),
                color = Orange,
                trackColor = SageGreen,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onStartRunClicked) { Text("start run",
                fontSize = 16.sp) }
        }
    }
}

@Composable
fun RecentRun() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "recent run",
            fontSize = 16.sp,
            color = OffWhite)
    }
    Spacer(modifier = Modifier.height(8.dp))
    Column(modifier = Modifier.fillMaxWidth().background(SageGreen).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "september 21",
                color = DarkGreen)
            Text(text = "29:14",
                color = DarkGreen)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "3.2 mi",
                color = DarkGreen)
            Text(text = "9:08 / mi",
                color = DarkGreen)

        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ForwrdTheme {
        Surface(color = DarkGreen) {
            HomeScreen()
        }
    }
}