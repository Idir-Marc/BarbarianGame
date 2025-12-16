package arias.devnomadenatif.barbariangame.ui.screens.leaderboard

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import arias.devnomadenatif.barbariangame.Barbarian
import arias.devnomadenatif.barbariangame.R
import arias.devnomadenatif.barbariangame.SmallBarbarian
import coil3.compose.rememberAsyncImagePainter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    context: Context,
    onBack: () -> Unit,
    viewModel: LeaderboardViewModel = viewModel()
) {
    val uiState = viewModel.uiState.value

    LaunchedEffect(Unit) {
        viewModel.loadLeaderboard()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.leaderboard_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.back))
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

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(uiState.errorMessage)
                }
            }

            else -> {
                val top10 = uiState.barbarians

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                when {
                                    dragAmount < 50 -> {
                                        onBack()
                                    }
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (top10.size >= 3) {
                        Podium(top10.take(3), context)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn {
                        itemsIndexed(top10.drop(3)) { index, barbarian ->
                            LeaderboardRow(
                                rank = index + 4,
                                barbarian = barbarian,
                                context = context
                            )
                        }
                    }
                }
            }
        }
    }
}

// Et Merci Chat-GPT :D
@Composable
fun Podium(barbarians: List<SmallBarbarian>, context: Context) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumItem(barbarians[1], "🥈", 90.dp, context)
        PodiumItem(barbarians[0], "🥇", 120.dp, context)
        PodiumItem(barbarians[2], "🥉", 80.dp, context)
    }
}

@Composable
fun PodiumItem(
    barbarian: SmallBarbarian,
    medal: String,
    size: Dp,
    context: Context
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val avatarFile = File(context.cacheDir, "avatar_${barbarian.avatarId}.png")
        val painter = if (avatarFile.exists())
            rememberAsyncImagePainter(avatarFile)
        else painterResource(R.drawable.avatar_default_background)

        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )

        Text(medal, fontSize = MaterialTheme.typography.headlineMedium.fontSize)
        Text(barbarian.name, fontWeight = FontWeight.Bold)
        Text("LOVE: ${barbarian.love}")
    }
}

@Composable
fun LeaderboardRow(
    rank: Int,
    barbarian: SmallBarbarian,
    context: Context
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "#$rank",
            modifier = Modifier.width(32.dp),
            fontWeight = FontWeight.Bold
        )

        val avatarFile = File(context.cacheDir, "avatar_${barbarian.avatarId}.png")
        val painter = if (avatarFile.exists())
            rememberAsyncImagePainter(avatarFile)
        else painterResource(R.drawable.avatar_default_background)

        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(barbarian.name, fontWeight = FontWeight.Medium)
            Text("LOVE: ${barbarian.love} • EXP: ${barbarian.exp}")
        }
    }
}
