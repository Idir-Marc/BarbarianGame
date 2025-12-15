package arias.devnomadenatif.barbariangame.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.BarbarianBody
import arias.devnomadenatif.barbariangame.Utils
import kotlinx.coroutines.launch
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

            try {
                val response = Utils.retrofitService.getMyBarbarian()

                when {
                    response.code() == 401 -> {
                        uiState.value = HomeUiState(
                            //DEBUG
                            //notAuthenticated = true,
                            barbare = null,
                            errorMessage = "Utilisateur non authentifié"
                        )
                    }

                    response.isSuccessful -> {
                        val body = response.body()
                        val barbare = if (body?.name.isNullOrEmpty()) {
                            null
                        } else {
                            body
                        }

                        Log.d("barbarian_game", "barbare : $barbare")


                        if (barbare == null) {
                            uiState.value = HomeUiState(
                                errorMessage = "Aucun barbare trouvé"
                            )
                        } else {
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
                    loadBarbarian()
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

}
