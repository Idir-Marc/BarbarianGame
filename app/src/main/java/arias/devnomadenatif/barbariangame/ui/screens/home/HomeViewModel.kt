package arias.devnomadenatif.barbariangame.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arias.devnomadenatif.barbariangame.*
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class HomeUiState(
    val isLoading: Boolean = false,
    val barbare: Barbarian? = null,
    val errorMessage: Int? = null, //TODO figure out how to convert to res id and effectively pass format arg*s*
    val errArg: String? = null,
    val notAuthenticated: Boolean = false
)

class HomeViewModel : ViewModel() {

    var uiState = androidx.compose.runtime.mutableStateOf(HomeUiState())
        private set

    fun loadBarbarian() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)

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
                        errArg = null,
                        errorMessage = R.string.error_home_barbariab_creation
                    )
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errArg = null,
                    errorMessage = R.string.network_error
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
                        errArg = null,
                        errorMessage = R.string.error_home_stats_update
                    )
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errArg = null,
                    errorMessage = R.string.network_error
                )
            }
        }
    }

    suspend fun loadBarbarianInternal(){
        try {
            val response = Utils.retrofitService.getMyBarbarian()

            when {
                response.code() == 401 -> {
                    uiState.value = HomeUiState(
                        barbare = null,
                        errArg = null,
                        errorMessage = R.string.error_not_authentified
                    )
                }

                response.isSuccessful -> {
                    val barbare = response.body()

                    if (barbare == null) {
                        uiState.value = HomeUiState(
                            errArg = null,
                            errorMessage = R.string.missing_barbarian
                        )
                    } else {
                        uiState.value = HomeUiState(
                            barbare = barbare
                        )
                    }
                }

                else -> {
                    uiState.value = HomeUiState(
                        errArg = "${response.code()}",
                        errorMessage = R.string.error_server
                    )
                }
            }
        } catch (e: Exception) {
            uiState.value = HomeUiState(
                errArg = null,
                errorMessage = R.string.network_error
            )
        }
    }
}
