package arias.devnomadenatif.barbariangame.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.AuthBody
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun Login (
        username: String,
        password: String,
        onSuccess: () -> Unit,
        tokenConsumer: (String) -> Unit,
    ) {
        if (username.isBlank() || password.isBlank() ) {
            uiState = uiState.copy(
                errorMessage = "Tous les champs sont requis"
            )
            return
        }

        viewModelScope.launch {
            uiState = LoginUiState(isLoading = true)

            try {
                val response = Utils.retrofitService.login(AuthBody(username, password))

                when {
                    response.isSuccessful -> {
                        // 200 : Authentufication réussie
                        uiState = LoginUiState()
                        tokenConsumer(response.body()!!.token)
                        Utils.populateProfile(username = username, pwd = password)
                        onSuccess()
                    }

                    response.code() == 401 -> {
                        // 401 : Identifiants incorrects
                        uiState = LoginUiState(
                            errorMessage = "Identifiants incorrects"
                        )
                    }

                    else -> {
                        uiState = LoginUiState(
                            errorMessage = "Erreur serveur (${response.code()})"
                        )
                    }
                }
            } catch (e: Exception) {
                uiState = LoginUiState(
                    errorMessage = "Erreur réseau" + e.message // DEBUG
                )
            }
        }
    }


    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }
}



