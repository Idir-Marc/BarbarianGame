package arias.devnomadenatif.barbariangame.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FightDetailDialog(
    fightId: Int,
    onDismiss: () -> Unit,
    viewModel: FightDetailViewModel = viewModel(
        key = "fight_detail_$fightId"
    )
) {
    val uiState = viewModel.uiState.value

    LaunchedEffect(fightId) {
        viewModel.loadFight(fightId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Détail du combat") },
        text = {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                uiState.errorMessage != null -> {
                    Text(uiState.errorMessage!!)
                }

                uiState.fight != null -> {
                    val log = uiState.fight.log

                    LazyColumn {
                        itemsIndexed(log.rounds) { index, round ->
                            Text(
                                text = "Round ${index + 1} : $round",
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        }
    )
}