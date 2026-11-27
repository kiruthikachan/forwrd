package com.example.forwrd.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.forwrd.ui.theme.MintGreen
import com.example.forwrd.ui.theme.MutedGreen
import com.example.forwrd.ui.theme.OffWhite
import com.example.forwrd.ui.theme.Orange
import com.example.forwrd.ui.theme.SageGreen

@Composable
fun ActiveRunScreen() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        RunHeader()
        Spacer(modifier = Modifier.height(24.dp))
        RunMap()
        Spacer(modifier = Modifier.height(24.dp))
        RunMetrics()
        Spacer(modifier = Modifier.height(40.dp))
        RunControls()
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

@Composable
fun RunMap () {
    Box(modifier = Modifier.fillMaxWidth().height(320.dp).background(color = MintGreen, shape = RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center)
    {
        //replace with visual map later
        Text(text = " [ map / GPS route ]",
            color = DarkGreen,
            fontSize = 14.sp)
    }
}

@Composable
fun RunMetrics () {
    Column(modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "2.46 mi",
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
                    text = "21:32",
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
                        text = "8:45 / mi",
                        fontSize = 28.sp,
                        color = OffWhite
                    )
            }
        }
    }
}

@Composable
fun RunControls () {
Row(modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(space = 35.dp,
        alignment = Alignment.CenterHorizontally)) {
    Button(onClick = {}, modifier = Modifier.width(140.dp).height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = DarkGreen)) {
        Text(text = "pause",
            fontSize = 22.sp)
    }
    Button(onClick = {}, modifier = Modifier.width(140.dp).height(52.dp),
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