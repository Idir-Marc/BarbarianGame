package com.nerjal.barbariangame.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nerjal.barbariangame.ui.screens.home.HomeScreen
import com.nerjal.barbariangame.ui.screens.login.LoginScreen
import com.nerjal.barbariangame.ui.screens.signup.SignUpScreen

import com.nerjal.barbariangame.ui.screens.AuthScreen

@Composable
fun MainScreenContent(
    isLoggedIn: Boolean,
    onLoginSuccess: () -> Unit,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }

    if (isLoggedIn) {
        when (currentScreen) {
            AuthScreen.HOME -> HomeScreen(
                onLogout = onLogout
            )

            else -> {}
        }
    } else {
        when (currentScreen) {
            AuthScreen.LOGIN -> LoginScreen(
                onLoginSuccess = onLoginSuccess,
                onSignUpClick = { currentScreen = AuthScreen.SIGN_UP }
            )

            AuthScreen.SIGN_UP -> SignUpScreen(
                onSignUpSuccess = { currentScreen = AuthScreen.LOGIN },
                onBackToLogin = { currentScreen = AuthScreen.LOGIN }
            )

            else -> {}
        }
    }
}
