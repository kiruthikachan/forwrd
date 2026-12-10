package com.example.forwrd

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.forwrd.ui.screens.*
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.forwrd.ui.components.BottomNavBar

enum class ForwrdScreen {
    Login,
    Register,
    Home,
    ActiveRun,
    History,
    Stats
}

@Composable
fun ForwrdApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = ForwrdScreen.valueOf(backStackEntry?.destination?.route ?: ForwrdScreen.Home.name)
    Scaffold(modifier = Modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            if (currentScreen == ForwrdScreen.Home || currentScreen == ForwrdScreen.History || currentScreen == ForwrdScreen.Stats)
            {
                BottomNavBar(currentScreen = currentScreen,
                    onNavigate = { screen ->
                        if (currentScreen != screen) {
                            navController.popBackStack(
                                ForwrdScreen.Home.name,
                                false
                            )
                            if (screen != ForwrdScreen.Home) {
                                navController.navigate(screen.name)
                            }
                        }

                    }
                )
            }
        }
    )
    { innerPadding ->
        NavHost(navController = navController,
            startDestination = ForwrdScreen.Home.name,
            modifier = Modifier.padding(innerPadding)) {
            composable(route = ForwrdScreen.Home.name) {
                HomeScreen(onStartRunClicked = {navController.navigate(ForwrdScreen.ActiveRun.name)})
            }
            composable(route = ForwrdScreen.ActiveRun.name) {
                ActiveRunScreen(
                    onFinishClicked = {
                        navController.popBackStack(ForwrdScreen.Home.name, false)
                    }
                )
            }
            composable(route = ForwrdScreen.History.name) {
                HistoryScreen()
            }
            composable(route = ForwrdScreen.Stats.name) {
                StatsScreen()
            }
            composable(route = ForwrdScreen.Login.name){
                LoginScreen()
            }
            composable(route = ForwrdScreen.Register.name) {
                RegisterScreen()
            }
        }
    }
}