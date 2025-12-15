package arias.devnomadenatif.barbariangame.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.FightOutcome
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

data class FightUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val outcome: FightOutcome? = null,
    val errorMessage: String? = null,
    val notAuthenticated: Boolean = false,
    val isCooldown: Boolean = false,
    val isCooldownSeconds: Int = 0
)

class FightViewModel : ViewModel(){
    var uiState = androidx.compose.runtime.mutableStateOf(FightUiState())
        private set

    fun fight(){
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

            try {
                val response = Utils.retrofitService.fight()


                if (response.isSuccessful) {
                    val fightOutcome = response.body()
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        outcome = fightOutcome
                    )

                } else if (response.code()==400) {
                    uiState.value = uiState.value.copy(
                        errorMessage = ("Aucun Barbare ou Aucun Adversaire disponible"),
                        isLoading = false
                    )
                } else if (response.code() == 401) {
                    uiState.value = uiState.value.copy(
                        notAuthenticated = true
                    )
                } else if (response.code() == 429) {
                    val content = response.errorBody()

                    try {
                        val contentString = content?.string()
                        val json = Json.parseToJsonElement(contentString!!)
                        val error = json.jsonObject["error"]?.toString()
                        val secondsRemaining = json.jsonObject["seconds_remaining"]?.toString()

                        //TODO : réinjecter le cooldown dans l'ui
                        uiState.value = uiState.value.copy(
                            isLoading = false,
                            errorMessage = error,
                            isCooldown = true,
                            isCooldownSeconds =  secondsRemaining!!.toInt()
                        )

                    } catch (e: Exception){
                        uiState.value = uiState.value.copy(
                            errorMessage = ("${content?.string()}"),
                            isLoading = false,
                        )
                    }
                    uiState.value = uiState.value.copy(
                        errorMessage = ("Cooldown actif : Attendez avant de relancer"),
                        isLoading = false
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