package com.nerjal.barbariangame

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.nerjal.barbariangame.ui.screens.MainScreenContent
import com.nerjal.barbariangame.ui.screens.home.HomeScreen
import com.nerjal.barbariangame.ui.screens.login.LoginScreen
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.nerjal.barbariangame.ui.theme.BarbarianGameTheme
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    var isLoggedIn: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WorkManager.getInstance(this)
            .cancelUniqueWork(WORK_NAME)
        Utils.load(this)
        isLoggedIn = Utils.isLoggedIn()
        enableEdgeToEdge()
        setContent {
            BarbarianGameTheme {
                //TODO : besoin scaffold ?
                MainScreenContent(
                    isLoggedIn = isLoggedIn ?:false,
                    onLogout = {
                        logout()
                    },
                    tokenConsumer = {
                        login(token = it)
                    },
                    healthChecker = { updateAvatarCache() }
                )
                }
            }
        }

    override fun onStop() {
        super.onStop()
        if (isLoggedIn == true) {
            WorkManager.getInstance(this)
                .enqueueUniquePeriodicWork(
                    WORK_NAME, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                    PeriodicWorkRequest.Builder(BackgroundPeriodicWorker::class.java, 1, TimeUnit.HOURS)
                        .setConstraints(
                            Constraints.Builder().setRequiresBatteryNotLow(true).build()
                        ) // avoid consuming battery power for a game
                        .build()
                )
        }
    }

    private fun updateAvatarCache() {
        if (!(isLoggedIn?:false)) return
        lifecycleScope.launch {
            val dir = baseContext.cacheDir
            val response = Utils.retrofitService.getAvatars()
            if (!response.isSuccessful) {
                clearToken()
                return@launch
            }
            response.body()?.forEach { avatar ->
                if (!File(dir, "avatar_${avatar.id}.png").exists()) {
                    // only download file if it doesn't exist locally
                    // we could also use a history of when avatars were last downloaded, to update them if changed
                    downloadToCache(avatar.uri, baseContext.cacheDir, avatar.id, Utils.apiToken)
                }
            }
        }
    }

    private fun logout() {
        if (!(isLoggedIn?:false)) return
        lifecycleScope.launch {
            val response = Utils.retrofitService.logout()
            if (!response.isSuccessful) {
                //TODO logout failure notification
                Log.e("barbarian_game_logout", "Unable to log out: ${response.message()}")
            }
            clearToken()
        }
    }

    private fun clearToken() {
        isLoggedIn = false
        Utils.invalidateToken(this)
    }

    fun login(token: String) {
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        preferences.edit {
            putString(PREF_TOKEN, token)
            putBoolean(PREF_LOGGED_IN, true)
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BarbarianGameTheme {
        Greeting("Android")
    }
}