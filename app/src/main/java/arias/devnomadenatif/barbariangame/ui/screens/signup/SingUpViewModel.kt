package arias.devnomadenatif.barbariangame.ui.screens.signup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.AuthBody
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch

data class SignUpUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SignUpViewModel : ViewModel() {

    var uiState by mutableStateOf(SignUpUiState())
        private set

    fun signUp(
        username: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (username.isBlank() || password.isBlank() ) {
            uiState = uiState.copy(
                errorMessage = "Tous les champs sont requis"
            )
            return
        }

        viewModelScope.launch {
            uiState = SignUpUiState(isLoading = true)

            try {
                val response = Utils.retrofitService.register(AuthBody(username, password))

                when {
                    response.isSuccessful -> {
                        // 200 : utilisateur créé
                        uiState = SignUpUiState()
                        onSuccess()
                    }

                    response.code() == 400 -> {
                        // 400 : nom d’utilisateur déjà pris
                        uiState = SignUpUiState(
                            errorMessage = "Nom d’utilisateur déjà pris"
                        )
                    }

                    else -> {
                        uiState = SignUpUiState(
                            errorMessage = "Erreur serveur (${response.code()})"
                        )
                    }
                }
            } catch (e: Exception) {
                uiState = SignUpUiState(
                    errorMessage = "Erreur réseau" + e.message
                )
            }
        }
    }


    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }
}
