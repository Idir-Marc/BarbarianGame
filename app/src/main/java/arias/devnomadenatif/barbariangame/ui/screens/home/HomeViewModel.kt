package arias.devnomadenatif.barbariangame.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.BarbarianBody
import arias.devnomadenatif.barbariangame.FightOutcome
import arias.devnomadenatif.barbariangame.SkillPointsBody
import arias.devnomadenatif.barbariangame.Utils
import arias.devnomadenatif.barbariangame.Utils.profile
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import retrofit2.HttpException

data class HomeUiState(
    val isLoading: Boolean = false,
    val barbare: Barbarian? = null,
    val errorMessage: String? = null,
    val notAuthenticated: Boolean = false
)

class HomeViewModel : ViewModel() {

    var uiState = androidx.compose.runtime.mutableStateOf(HomeUiState())
        private set

    fun loadBarbarian() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)
            Log.d("barbarian_game", "PREMIER")

            try {
                loadBarbarianInternal()
            } catch (e: HttpException) {}
        }
    }

    fun createBarbarian(
        name: String,
        avatarId: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                val response = Utils.retrofitService.createOrResetBarbarian(
                    BarbarianBody(name, avatarId)
                )

                if (response.isSuccessful) {
                    loadBarbarianInternal()
                    onSuccess()
                } else if (response.code() == 401) {
                    uiState.value = uiState.value.copy(
                        notAuthenticated = true
                    )
                } else {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Erreur lors de la création du barbare"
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

    fun updateStats(body: SkillPointsBody) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                val response = Utils.retrofitService.spendSkillPoints(body)

                if (response.isSuccessful) {
                    loadBarbarianInternal()
                } else if (response.code() == 401) {
                    uiState.value = uiState.value.copy(notAuthenticated = true)
                } else {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Erreur lors de la mise à jour des stats"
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

    suspend fun loadBarbarianInternal(){
        try {
            Log.d("barbarian_game", "DEUXIEME")
            val response = Utils.retrofitService.getMyBarbarian()
            Log.d("barbarian_game", response.toString())

            when {
                response.code() == 401 -> {
                    Log.d("barbarian_game", "TROISIEME")
                    uiState.value = HomeUiState(
                        //DEBUG
                        //notAuthenticated = true,
                        barbare = null,
                        errorMessage = "Utilisateur non authentifié"
                    )
                }

                response.isSuccessful -> {
                    Log.d("barbarian_game", "SUCCES")
                    val barbare = response.body()

                    Log.d("barbarian_game", "barbare : $barbare")


                    if (barbare == null) {
                        Log.d("barbarian_game", "BARBARE NULL")
                        uiState.value = HomeUiState(
                            errorMessage = "Aucun barbare trouvé"
                        )
                    } else {
                        Log.d("barbarian_game", "BARBARE NON NULL")
                        uiState.value = HomeUiState(
                            barbare = barbare
                        )
                    }
                }

                else -> {
                    uiState.value = HomeUiState(
                        errorMessage = "Erreur serveur (${response.code()})"
                    )
                }
            }
        } catch (e: Exception) {
            uiState.value = HomeUiState(
                errorMessage = "Erreur réseau"
            )
        }
    }
}
