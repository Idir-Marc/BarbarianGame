package arias.devnomadenatif.barbariangame.ui.screens

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import arias.devnomadenatif.barbariangame.Utils
import arias.devnomadenatif.barbariangame.ui.screens.history.HistoryScreen
import arias.devnomadenatif.barbariangame.ui.screens.home.HomeScreen
import arias.devnomadenatif.barbariangame.ui.screens.leaderboard.LeaderboardScreen
import arias.devnomadenatif.barbariangame.ui.screens.login.LoginScreen
import arias.devnomadenatif.barbariangame.ui.screens.signup.SignUpScreen

@Composable
fun MainScreenContent(
    context: Context,
    tokenConsumer: (String) -> Unit,
    onLogout: () -> Unit
) {
    var isLoggedIn by remember { mutableStateOf(Utils.isLoggedIn()) }
    var currentScreen by remember {
        mutableStateOf(
            if (isLoggedIn) AuthScreen.HOME else AuthScreen.LOGIN
        )
    }

    when {
        !isLoggedIn -> {
            when (currentScreen) {
                AuthScreen.LOGIN -> LoginScreen(
                    onLoginSuccess = {
                        isLoggedIn = true
                        currentScreen = AuthScreen.HOME
                    },
                    onSignUpClick = {
                        currentScreen = AuthScreen.SIGN_UP
                    },
                    tokenConsumer = tokenConsumer
                )

                AuthScreen.SIGN_UP -> SignUpScreen(
                    onSignUpSuccess = {
                        currentScreen = AuthScreen.LOGIN
                    },
                    onBackToLogin = {
                        currentScreen = AuthScreen.LOGIN
                    }
                )

                else -> {
                    currentScreen = AuthScreen.LOGIN
                }
            }
        }

        else -> {
            when (currentScreen) {
                AuthScreen.HOME -> HomeScreen(
                    onLogout = {
                        onLogout()
                        isLoggedIn = false
                        currentScreen = AuthScreen.LOGIN
                    },
                    moveToLoginScreen = {
                        isLoggedIn = false
                        currentScreen = AuthScreen.LOGIN
                    },
                    onGoToLeaderboard = {
                        currentScreen = AuthScreen.LEADERBOARD
                    },
                    onGoToHistory = {
                        currentScreen = AuthScreen.HISTORY
                    },
                    context = context,
                    tokenConsumer = tokenConsumer
                )

                AuthScreen.LEADERBOARD -> LeaderboardScreen(
                    context = context,
                    onBack = {
                        currentScreen = AuthScreen.HOME
                    }
                )

                AuthScreen.HISTORY -> HistoryScreen(
                    onBack = {
                        currentScreen = AuthScreen.HOME
                    }
                )

                else -> {
                    currentScreen = AuthScreen.HOME
                }
            }
        }
    }
}
