package arias.devnomadenatif.barbariangame

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import arias.devnomadenatif.barbariangame.ui.screens.MainScreenContent
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import arias.devnomadenatif.barbariangame.ui.theme.BarbarianGameTheme
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WorkManager.getInstance(this)
            .cancelUniqueWork(WORK_NAME)
        Utils.load(this)
        enableEdgeToEdge()
        setContent {
            BarbarianGameTheme {
                //TODO : besoin scaffold ?
                MainScreenContent(
                    this,
                    onLogout = {
                        logout()
                    },
                    tokenConsumer = {
                        login(token = it)
                    },
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (Utils.isLoggedIn()) {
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

    private fun logout() {
        // old if (!(Utils.isLoggedIn())) return
        lifecycleScope.launch {
            val response = Utils.retrofitService.logout()
            if (!response.isSuccessful) {
                if (!(Utils.isLoggedIn())) {
                    Log.e("barbarian_game_logout", "Unable to log out: not logged in")
                }
                //TODO logout failure notification
                Log.e("barbarian_game_logout", "Unable to log out: ${response.message()}")
            }
            clearToken()
        }
    }

    private fun clearToken() {
        Utils.invalidateToken(this)
    }

    fun login(token: String) {
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        preferences.edit {
            putString(PREF_TOKEN, token)
            putBoolean(PREF_LOGGED_IN, true)
        }
        Utils.apiToken = token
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