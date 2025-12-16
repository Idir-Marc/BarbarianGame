package arias.devnomadenatif.barbariangame.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Fight
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = false,
    val fights: List<Fight> = emptyList(),
    val errorMessage: String? = null
)

class HistoryViewModel : ViewModel() {

    var uiState = androidx.compose.runtime.mutableStateOf(HistoryUiState())
        private set

    fun loadHistory() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                val response = Utils.retrofitService.getMyFights()
                if (response.isSuccessful) {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        fights = response.body().orEmpty()
                            .sortedByDescending { it.createdAt }
                    )
                } else {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Erreur serveur (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erreur réseau"
                )
            }
        }
    }
}