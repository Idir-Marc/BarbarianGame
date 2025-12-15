package arias.devnomadenatif.barbariangame.ui.screens.home

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import arias.devnomadenatif.barbariangame.R
import arias.devnomadenatif.barbariangame.updateAvatarCache
import coil3.compose.rememberAsyncImagePainter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    moveToLoginScreen: () -> Unit,
    context: Context,
    viewModel: HomeViewModel = viewModel()
) {

    val uiState = viewModel.uiState.value
    var showCreateDialog by remember { mutableStateOf(false) }
    var fightDialog by remember { mutableStateOf(false) }
    var fightDialogKey by remember { mutableStateOf(0) } // rendre le viewmodel fight unique

    LaunchedEffect(Unit) {
        if (!updateAvatarCache(context)) {
            moveToLoginScreen()
        } else {
            viewModel.loadBarbarian()
        }
    }


    if (showCreateDialog) {
        CreateBarbarianDialog(
            availableAvatarIds = listOf(1, 2, 3, 4, 5),
            onDismiss = {     showCreateDialog = false },
            onConfirm = { name, avatarId ->
                viewModel.createBarbarian(
                    name = name,
                    avatarId = avatarId,
                    onSuccess = {
                        showCreateDialog = false
                    }
                )
            }
        )
    }

    if (fightDialog) {
        CreateFightDialog(
            onDismiss = { fightDialog = false },
            onSuccess = {
                fightDialog = false
                viewModel.loadBarbarian()
            },
            context = context,
            barbarian = uiState.barbare!!,
            fightDialogKey = fightDialogKey
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Barbarian Game") },
                actions = {
                    TextButton(onClick = {
                        onLogout()
                        //moveToLoginScreen()
                    }) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { padding ->

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.notAuthenticated -> {
                LaunchedEffect(Unit) {
                    moveToLoginScreen()
                }
            }

            uiState.barbare == null -> {
                // Aucun barbare existant
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Aucun barbare trouvé")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                        showCreateDialog = true
                    }) {
                        Text("Créer mon barbare")
                    }
                }
            }

            else -> {
                val barbarian = uiState.barbare

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                when {
                                    dragAmount > 50 -> {
                                        // TODO: onGoToHistory()
                                    }
                                    dragAmount < -50 -> {
                                        // TODO: onGoToLeaderboard()
                                    }
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Barbarian header
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        //ici GPT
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

                    // Create new barbarian
                    Button(
                        onClick = {
                            // TODO: confirm delete
                            showCreateDialog = true
                        },
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text("Créer un nouveau barbare")
                    }

                    // Stats
                    Card(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Statistiques",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("Points disponibles : ${barbarian.skillPoints}")
                            Text("Attaque : ${barbarian.attack}")
                            Text("Défense : ${barbarian.defense}")
                            Text("Précision : ${barbarian.accuracy}")
                            Text("Évasion : ${barbarian.evasion}")

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Formulaire d’amélioration (placeholder)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        // stats update button
                        Button(
                            onClick = {
                                // TODO: mise à jour stats (grisé par défaut)
                                //viewModel.updateStats(statform)
                            },
                            content = {
                                Text("mettre à jour les stats")
                            },
                            modifier = Modifier.padding(8.dp)
                        )

                    }

                    // Fight button
                    Button(
                        onClick = {
                            fightDialogKey++
                            fightDialog = true
                        },
                        content = {
                            Text("BAGAR !", fontWeight = FontWeight.Bold)
                        },
                        modifier = Modifier.padding(8.dp).fillMaxWidth().offset(y = 256.dp)

                    )
                }
            }
        }
    }
}