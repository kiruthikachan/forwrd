package com.example.forwrd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.forwrd.ForwrdScreen
import com.example.forwrd.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.forwrd.ui.theme.ForwrdTheme

@Composable
fun BottomNavBar(
    currentScreen: ForwrdScreen,
    onNavigate: (ForwrdScreen) -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()
        .background(DarkGreen)
        .navigationBarsPadding()
        .padding(horizontal = 24.dp))
    {
        HorizontalDivider(color = MutedGreen)

    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        NavItem(label = "home",
            selected = currentScreen == ForwrdScreen.Home,
            onClick = {onNavigate(ForwrdScreen.Home)})
        NavItem(label = "history",
            selected = currentScreen == ForwrdScreen.History,
            onClick = {onNavigate(ForwrdScreen.History)})
        NavItem (label = "stats",
            selected = currentScreen == ForwrdScreen.Stats,
            onClick = {onNavigate(ForwrdScreen.Stats)})
        NavItem(
            label = "log out",
            selected = false,
            onClick = onLogoutClick
        )
        }
    }
}

@Composable
fun NavItem (label: String, selected : Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label,
            color = if (selected) OffWhite else MutedGreen)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.size(5.dp).background(color = if (selected) Orange else MutedGreen,
            shape = CircleShape))
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavBarPreview() {
    ForwrdTheme {
        BottomNavBar(
            currentScreen = ForwrdScreen.Home,
            onNavigate = {},
            onLogoutClick = {}
        )
    }
}