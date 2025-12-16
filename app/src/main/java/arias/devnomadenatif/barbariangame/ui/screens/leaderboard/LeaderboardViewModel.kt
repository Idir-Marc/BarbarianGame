package arias.devnomadenatif.barbariangame.ui.screens.leaderboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.SmallBarbarian
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch

data class LeaderboardUiState(
    val isLoading: Boolean = false,
    val barbarians: List<SmallBarbarian> = emptyList(),
    val errorMessage: String? = null
)

class LeaderboardViewModel : ViewModel() {

    var uiState = androidx.compose.runtime.mutableStateOf(LeaderboardUiState())
        private set

    fun loadLeaderboard() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                Log.d("barbarian_game", "Leaderboard: Loading")
                val response = Utils.retrofitService.getLeaderboard()
                Log.d("barbarian_game", "Leaderboard: $response")

                if (response.isSuccessful) {
                    Log.d("barbarian_game", "Leaderboard: Success")
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        barbarians = response.body()?.take(10) ?: emptyList()
                    )
                    Log.d("barbarian_game", "Leaderboard: ${uiState.value.barbarians}")
                } else {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Erreur serveur (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erreur réseau (${e.message})"
                )
            }
        }
    }
}
