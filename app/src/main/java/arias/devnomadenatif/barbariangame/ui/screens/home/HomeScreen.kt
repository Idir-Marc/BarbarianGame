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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import arias.devnomadenatif.barbariangame.AuthBody
import arias.devnomadenatif.barbariangame.R
import arias.devnomadenatif.barbariangame.SkillPointsBody
import arias.devnomadenatif.barbariangame.ui.screens.misc.StatChip
import arias.devnomadenatif.barbariangame.Utils
import arias.devnomadenatif.barbariangame.updateAvatarCache
import coil3.compose.rememberAsyncImagePainter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    moveToLoginScreen: () -> Unit,
    onGoToLeaderboard: () -> Unit,
    onGoToHistory: () -> Unit,
    context: Context,
    tokenConsumer: (String) -> Unit,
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
            onDismiss = {     showCreateDialog = false },
            onConfirm = { name, avatarId ->
                viewModel.createBarbarian(
                    name = name,
                    avatarId = avatarId,
                    onSuccess = {
                        showCreateDialog = false
                    }
                )
            },
            context = context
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
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    TextButton(onClick = {
                        onLogout()
                        //moveToLoginScreen()
                    }) {
                        Text(stringResource(R.string.logout))
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.barbare != null) {
                Button(
                    onClick = {
                        fightDialogKey++
                        fightDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(64.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        stringResource(R.string.button_fight),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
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
                        Utils.profile?.also { profile -> profile.username.also { username -> profile.pwd.also {pwd ->
                            val r = Utils.retrofitService.login(AuthBody(username, pwd))
                            if (r.isSuccessful) {
                                r.body()?.also {
                                    tokenConsumer(it.token)
                                    return@LaunchedEffect
                                }
                            }
                        }} }
                        moveToLoginScreen()
                    }
                }

                uiState.barbare == null -> {
                    Utils.updateProfile(context) // record login if need be
                    // Aucun barbare existant
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(stringResource(R.string.missing_barbarian))
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                showCreateDialog = true
                            }) {
                            Text(stringResource(R.string.create_barbarian))
                        }
                    }
                }

                else -> {
                    val barbarian = uiState.barbare

                    Utils.populateProfile(barbarianName = barbarian.name, level = barbarian.love, exp = barbarian.exp)
                    //TODO fetch fights list, acquire number of fights since idle (and possibly cache them?)
                    Utils.updateProfile(context)

                    // setup pour l'amélioration des stats
                    var attack by remember { mutableStateOf(barbarian.attack) }
                    var defense by remember { mutableStateOf(barbarian.defense) }
                    var accuracy by remember { mutableStateOf(barbarian.accuracy) }
                    var evasion by remember { mutableStateOf(barbarian.evasion) }

                    val baseAttack = barbarian.attack
                    val baseDefense = barbarian.defense
                    val baseAccuracy = barbarian.accuracy
                    val baseEvasion = barbarian.evasion

                    val pointsUsed =
                        (attack - baseAttack) +
                                (defense - baseDefense) +
                                (accuracy - baseAccuracy) +
                                (evasion - baseEvasion)

                    val pointsRemaining = barbarian.skillPoints - pointsUsed

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    when {
                                        dragAmount > 50 -> {
                                            onGoToHistory()
                                        }

                                        dragAmount < -50 -> {
                                            onGoToLeaderboard()
                                            Log.d("barbarian_game","Slider TRIGGER")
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
                            val avatarFile =
                                File(context.cacheDir, "avatar_${barbarian.avatarId}.png")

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
                            Text(stringResource(R.string.create_new_barbarian))
                        }

                        // Stats
                        Card(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        stringResource(R.string.stats_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        stringResource(R.string.available_points, pointsRemaining),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (pointsRemaining > 0)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.error
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                StatChip(
                                    label = stringResource(R.string.hp_max, barbarian.hpMax),
                                    icon = "❤\uFE0F"

                                )

                                StatRow(
                                    label = stringResource(R.string.stat_atk),
                                    value = attack,
                                    canIncrement = pointsRemaining > 0,
                                    canDecrement = attack > baseAttack,
                                    onIncrement = { attack++ },
                                    onDecrement = { attack-- }
                                )

                                StatRow(
                                    label = stringResource(R.string.stat_def),
                                    value = defense,
                                    canIncrement = pointsRemaining > 0,
                                    canDecrement = defense > baseDefense,
                                    onIncrement = { defense++ },
                                    onDecrement = { defense-- }
                                )

                                StatRow(
                                    label = stringResource(R.string.stat_pre),
                                    value = accuracy,
                                    canIncrement = pointsRemaining > 0,
                                    canDecrement = accuracy > baseAccuracy,
                                    onIncrement = { accuracy++ },
                                    onDecrement = { accuracy-- }
                                )

                                StatRow(
                                    label = stringResource(R.string.stat_eva),
                                    value = evasion,
                                    canIncrement = pointsRemaining > 0,
                                    canDecrement = evasion > baseEvasion,
                                    onIncrement = { evasion++ },
                                    onDecrement = { evasion-- }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                            }

                            Button(
                                onClick = {
                                    viewModel.updateStats(
                                        SkillPointsBody(
                                            attack = attack - baseAttack,
                                            defense = defense - baseDefense,
                                            accuracy = accuracy - baseAccuracy,
                                            evasion = evasion - baseEvasion
                                        )
                                    )
                                },
                                enabled = pointsUsed > 0,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text(stringResource(R.string.button_confirm_stats))
                            }
                            //TODO bouton d'annulation

                        }

                        // Fight button
                        Button(
                            onClick = {
                                fightDialogKey++
                                fightDialog = true
                            },
                            content = {
                                Text(stringResource(R.string.button_fight), fontWeight = FontWeight.Bold)
                            },
                            modifier = Modifier.padding(8.dp).fillMaxWidth().offset(y = 256.dp)

                        )
                    }
                }
            }
        }
    }
}