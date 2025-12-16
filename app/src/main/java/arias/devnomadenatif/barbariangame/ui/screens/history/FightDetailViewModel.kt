package arias.devnomadenatif.barbariangame.ui.screens.history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Fight
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch

data class FightDetailUiState(
    val isLoading: Boolean = false,
    val fight: Fight? = null,
    val errorMessage: String? = null
)

class FightDetailViewModel : ViewModel() {

    var uiState = androidx.compose.runtime.mutableStateOf(FightDetailUiState())
        private set

    fun loadFight(id: Int) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                Log.d("fight_detail", "loadFight, id: ${id}")
                val response = Utils.retrofitService.getFight(id)
                Log.d("fight_detail", response.toString())

                if (response.isSuccessful) {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        fight = response.body()
                    )
                } else {
                    Log.d("fight_detail", "error")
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