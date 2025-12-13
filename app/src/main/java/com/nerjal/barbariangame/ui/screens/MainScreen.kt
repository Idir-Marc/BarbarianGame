package com.nerjal.barbariangame.ui.screens

import androidx.compose.runtime.Composable
import com.nerjal.barbariangame.ui.screens.home.HomeScreen
import com.nerjal.barbariangame.ui.screens.login.LoginScreen

@Composable
fun MainScreen(
    isLoggedIn: Boolean,
    onLoginSuccess: () -> Unit,
    onLogout: () -> Unit
) {
    if (isLoggedIn) {
        HomeScreen(onLogout)
    } else {
        LoginScreen(onLoginSuccess)
    }
}