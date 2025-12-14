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
    tokenConsumer: (String) -> Unit,
    onLogout: () -> Unit,
    healthChecker: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
    var localIsLoggedIn by remember { mutableStateOf(isLoggedIn) }

    if (localIsLoggedIn) {
        HomeScreen(
            onLogout = { onLogout()
                localIsLoggedIn = false
                currentScreen = AuthScreen.LOGIN

            }
        )
    } else {
        when (currentScreen) {
            AuthScreen.LOGIN -> LoginScreen(
                onLoginSuccess = { localIsLoggedIn = true
                    currentScreen = AuthScreen.HOME
                },
                onSignUpClick = { currentScreen = AuthScreen.SIGN_UP },
                tokenConsumer = tokenConsumer
            )

            AuthScreen.SIGN_UP -> SignUpScreen(
                onSignUpSuccess = { currentScreen = AuthScreen.LOGIN },
                onBackToLogin = { currentScreen = AuthScreen.LOGIN }
            )

            else -> {}
        }
    }
}
