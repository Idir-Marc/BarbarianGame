package arias.devnomadenatif.barbariangame.ui.screens.home

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.R
import arias.devnomadenatif.barbariangame.ui.screens.misc.StatChip
import coil3.compose.rememberAsyncImagePainter
import java.io.File

@Composable
fun CreateFightDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    context: Context,
    barbarian: Barbarian,
    fightDialogKey: Int,
    viewModel: FightViewModel = viewModel(
        key = "FightViewModel_$fightDialogKey"
    )
) {
    val uiState = viewModel.uiState.value
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit){
        viewModel.fight()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fight_summary)) },
        text = {
            Column {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator()
                    }

                    uiState.isSuccess -> {
                        val outcome = uiState.outcome!!
                        val opponent = outcome.opponent

                        // Barbarian header
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val avatarFile = File(context.cacheDir, "avatar_${barbarian.avatarId}.png")

                            val painter: Painter = if (avatarFile.exists()) {
                                rememberAsyncImagePainter(avatarFile)
                            } else {
                                painterResource(id = R.drawable.avatar_default_background) // fallback si le fichier n'existe pas
                            }

                            Image(
                                painter,
                                contentDescription = "Avatar",
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    barbarian.name,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    "LOVE ${barbarian.love} • EXP ${barbarian.exp}"
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column { // TODO : Si nom barbare trop long, avatar disparaît...
                                Text(
                                    opponent.name,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    "LOVE ${opponent.love} • EXP ${opponent.exp}"
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            val avatarFile = File(context.cacheDir, "avatar_${opponent.avatarId}.png")

                            val painter: Painter = if (avatarFile.exists()) {
                                rememberAsyncImagePainter(avatarFile)
                            } else {
                                painterResource(id = R.drawable.avatar_default_background)
                            }

                            Image(
                                painter = painter,
                                contentDescription = "Avatar",
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            val winnerName = if (outcome.winnerId == barbarian.id) barbarian.name else opponent.name

                            Text(
                                text = stringResource(R.string.fight_winner, winnerName),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )

                            StatChip(
                                icon = "⭐",
                                label = "+${outcome.expGain} EXP"
                            )
                        }

                        error?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    uiState.isCooldown ->{
                        Text(stringResource(R.string.fight_cooldown, uiState.isCooldownSeconds))
                    }

                    uiState.notAuthenticated -> {
                        LaunchedEffect(Unit) {
                            onDismiss()
                        }
                    }
                }
            }
        },

        //TODO : cas où le serveur ne renvoie pas de combat
        confirmButton = {
            TextButton(
                onClick = {
                    onSuccess()
                }
            ){
                Text(stringResource(R.string.fight_leave))
            }
        }
    )
}
