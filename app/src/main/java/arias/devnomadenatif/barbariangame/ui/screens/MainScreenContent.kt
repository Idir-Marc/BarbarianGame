package arias.devnomadenatif.barbariangame.ui.screens

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import arias.devnomadenatif.barbariangame.Utils
import arias.devnomadenatif.barbariangame.ui.screens.home.HomeScreen
import arias.devnomadenatif.barbariangame.ui.screens.login.LoginScreen
import arias.devnomadenatif.barbariangame.ui.screens.signup.SignUpScreen

@Composable
fun MainScreenContent(
    context: Context,
    tokenConsumer: (String) -> Unit,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
    var localIsLoggedIn by remember { mutableStateOf(Utils.isLoggedIn()) }

    if (localIsLoggedIn) {
        HomeScreen(
            //TODO homogénéiser les deux paramètres (peuvent être facilement fusionnés)
            onLogout = {
                onLogout()
                localIsLoggedIn = false
            },
            moveToLoginScreen = { currentScreen = AuthScreen.LOGIN },
            context = context,
            tokenConsumer = tokenConsumer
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

            AuthScreen.HOME -> HomeScreen(
                //TODO homogénéiser les deux paramètres (peuvent être facilement fusionnés)
                onLogout = {
                    onLogout()
                    localIsLoggedIn = false
                },
                moveToLoginScreen = { currentScreen = AuthScreen.LOGIN },
                context = context,
                tokenConsumer = tokenConsumer
            )


            else -> {}
        }
    }
}
