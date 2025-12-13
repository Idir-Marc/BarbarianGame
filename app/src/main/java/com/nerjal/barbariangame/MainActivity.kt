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
import com.nerjal.barbariangame.ui.screens.MainScreen
import com.nerjal.barbariangame.ui.screens.home.HomeScreen
import com.nerjal.barbariangame.ui.screens.login.LoginScreen
import com.nerjal.barbariangame.ui.theme.BarbarianGameTheme
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    var isLoggedIn: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadPreferences()
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        isLoggedIn = preferences.getBoolean("loggedIn", false)
        enableEdgeToEdge()
        setContent {
            BarbarianGameTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Greeting("Android", Modifier.padding(innerPadding))
                    MainScreen(
                        isLoggedIn = isLoggedIn ?:false,
                        onLogout = {
                            logout()
                        },
                        onLoginSuccess = {
                            login(token = PREF_TOKEN)
                        }
                    )
                    }
                }
            }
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
        Utils.apiToken = null
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        val editor = preferences.edit()
        editor.putBoolean(PREF_LOGGED_IN, false)
        editor.remove(PREF_TOKEN)
    }

    fun loadPreferences() {
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        val editor = preferences.edit()
        val apiBase: String
        if (!preferences.contains(PREF_LOGGED_IN)) {
            editor.putBoolean(PREF_LOGGED_IN, false)
        }
        if (!preferences.contains(PREF_DEV_MODE)) {
            editor.putBoolean(PREF_DEV_MODE, false)
        }
        if (!preferences.contains(PREF_API_BASE)) {
            editor.putString(PREF_API_BASE, DEFAULT_API_BASE)
            apiBase = DEFAULT_API_BASE
        } else {
            apiBase = preferences.getString(PREF_API_BASE, null)?:DEFAULT_API_BASE
        }
        if (!preferences.contains(PREF_API_SUFFIX)) {
            editor.putString(PREF_API_SUFFIX, DEFAULT_API_SUFFIX)
            Utils.apiUriSuffix = DEFAULT_API_SUFFIX
        } else {
            Utils.apiUriSuffix = preferences.getString(PREF_API_SUFFIX, null)?:DEFAULT_API_SUFFIX
        }
        if (!preferences.getBoolean(PREF_LOGGED_IN, false) && preferences.contains(PREF_TOKEN)) {
            editor.remove(PREF_TOKEN)
        } else {
            val token = preferences.getString(PREF_TOKEN, null)
            token?.also { Utils.apiToken = it }
        }
        Utils.registerRetrofit(apiBase)
    }

    fun login(token: String) {
        val preferences = this.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
        val editor = preferences.edit()
        editor.putString(PREF_TOKEN, token)
        editor.putBoolean(PREF_LOGGED_IN, true)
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