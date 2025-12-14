package arias.devnomadenatif.barbariangame.ui.screens.home

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import arias.devnomadenatif.barbariangame.updateAvatarCache
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    moveToLoginScreen: () -> Unit,
    context: Context,
    viewModel: HomeScreenViewModel = viewModel()
) {
    viewModel.viewModelScope.launch {
        if (!updateAvatarCache(context)) {
            moveToLoginScreen()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Barbarian Game") },
                actions = {
                    TextButton(onClick = {
                        onLogout()
                        moveToLoginScreen()
                    }) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text("Bienvenue, barbare !")
        }
    }
}
