package com.example.forwrd

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.forwrd.ui.screens.*
import com.example.forwrd.ui.components.BottomNavBar
import com.example.forwrd.ui.viewmodel.AuthViewModel

enum class ForwrdScreen {
    Login,
    Register,
    Home,
    ActiveRun,
    History,
    Stats
}

@Composable
fun ForwrdApp(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = ForwrdScreen.valueOf(
        backStackEntry?.destination?.route
            ?: ForwrdScreen.Login.name
    )

    val user = authViewModel.user

    LaunchedEffect(user, backStackEntry) {
        if (backStackEntry != null) {
            if (user != null &&
                (currentScreen == ForwrdScreen.Login ||
                        currentScreen == ForwrdScreen.Register)
            ) {
                navController.navigate(ForwrdScreen.Home.name) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            } else if (user == null &&
                currentScreen != ForwrdScreen.Login &&
                currentScreen != ForwrdScreen.Register
            ) {
                navController.navigate(ForwrdScreen.Login.name) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            if (user != null &&
                (currentScreen == ForwrdScreen.Home ||
                        currentScreen == ForwrdScreen.History ||
                        currentScreen == ForwrdScreen.Stats)
            ) {
                BottomNavBar(
                    currentScreen = currentScreen,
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
                    },
                    onLogoutClick = {
                        authViewModel.logout()
                    }
                )            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = ForwrdScreen.Login.name,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(ForwrdScreen.Login.name) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onRegisterClick = {
                        navController.navigate(
                            ForwrdScreen.Register.name
                        )
                    }
                )
            }

            composable(ForwrdScreen.Register.name) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ForwrdScreen.Home.name) {
                if (user != null) {
                    HomeScreen(
                        userId = user.uid,
                        onStartRunClicked = {
                            navController.navigate(
                                ForwrdScreen.ActiveRun.name
                            )
                        }
                    )
                }
            }
            composable(ForwrdScreen.ActiveRun.name) {
                if (user != null) {
                    ActiveRunScreen(
                        onFinishClicked = {
                            navController.popBackStack(
                                ForwrdScreen.Home.name,
                                false
                            )
                        }
                    )
                }
            }

            composable(ForwrdScreen.History.name) {
                if (user != null) {
                    HistoryScreen(userId = user.uid)
                }
            }

            composable(ForwrdScreen.Stats.name) {
                if (user != null) {
                    StatsScreen(userId = user.uid)
                }
            }
        }
    }
}