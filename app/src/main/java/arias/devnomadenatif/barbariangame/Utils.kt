package arias.devnomadenatif.barbariangame

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.edit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import java.io.File
import java.io.FileNotFoundException
import java.net.URL

object Utils {
    lateinit var retrofitService : ApiService
        private set
    lateinit var apiUriSuffix : String
    lateinit var apiUserAgent : String
    var apiToken: String? = null
    var profile: UserProfile? = null
        private set
    private var profileMod: Boolean = false
    private var initialized: Boolean = false

    fun isLoggedIn() = apiToken != null

    fun load(appContext: Context) {
        if (initialized) return
        val preferences = appContext.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE)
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
            apiUriSuffix = DEFAULT_API_SUFFIX
        } else {
            apiUriSuffix = preferences.getString(PREF_API_SUFFIX, null)?:DEFAULT_API_SUFFIX
        }
        if (!preferences.getBoolean(PREF_LOGGED_IN, false) && preferences.contains(PREF_TOKEN)) {
            editor.remove(PREF_TOKEN)
        } else {
            val token = preferences.getString(PREF_TOKEN, null)
            token?.also { apiToken = it }
            val profileJson = preferences.getString(PREF_PROFILE, null)
            profileJson?.also { profile = Json.decodeFromString(it) }
        }
        editor.apply()
        registerRetrofit(apiBase)
        initialized = true
    }

    fun populateProfile(
        barbarianName: String? = null, username: String? = null, pwd: String? = null, level: Int? = null,
        exp: Int? = null, lastKnownFight: Int? = null, lastKnownFightTime: Long? = null
    ) {
        var p = this.profile
        if (p == null) {
            this.profile = UserProfile(
                barbarianName, username?:return, pwd?:return, level?:1, exp?:0, lastKnownFight?:0, lastKnownFightTime?:0)
            this.profileMod = true
            return
        }
        var mod = false
        if (barbarianName != null && barbarianName != p.barbarianName) {
            mod = true
            p = p.copy(barbarianName = barbarianName)
        }
        if (username != null && username != p.username) {
            mod = true
            p = p.copy(username = username)
        }
        if (pwd != null && pwd != p.pwd) {
            mod = true
            p = p.copy(pwd = pwd)
        }
        if (level != null && level != p.level) {
            mod = true
            p = p.copy(level = level)
        }
        if (exp != null && exp != p.exp) {
            mod = true
            p = p.copy(exp = exp)
        }
        if (lastKnownFight != null && lastKnownFight != p.lastKnownFight) {
            mod = true
            p = p.copy(lastKnownFight = lastKnownFight)
        }
        if (lastKnownFightTime != null && lastKnownFightTime != p.lastKnownFightTime) {
            mod = true
            p = p.copy(lastKnownFightTime = lastKnownFightTime)
        }
        if (mod) {
            this.profileMod = true
            this.profile = p
        }
    }

    fun updateProfile(appContext: Context) {
        if (!profileMod) return
        appContext.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE).edit {
            putString(PREF_PROFILE, Json.encodeToString(profile))
        }
    }

    fun invalidateToken(appContext: Context) {
        apiToken = null
        profile = null
        profileMod = false
        appContext.getSharedPreferences(PREF_FILE_NAME, MODE_PRIVATE).edit {
            putBoolean(PREF_LOGGED_IN, false)
            remove(PREF_TOKEN)
            remove(PREF_PROFILE)
        }
    }

    fun registerRetrofit(apiUriBase: String) {
        val client = OkHttpClient.Builder()
            .addInterceptor(UriSuffixInterceptor())
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(TokenInterceptor())
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(apiUriBase)
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
        retrofitService = retrofit.create(ApiService::class.java)
    }

    fun createNotificationChannel(appContext: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = appContext.getString(R.string.passive_notification_channel_id)
            val desc = appContext.getString(R.string.passive_notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(APP_NAME, name, importance).apply {
                description = desc
            }
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun createOrUpdateNotification(appContext: Context, name: String, levelUp: Int?, expUp: Int?, battles: Int) {
        createNotificationChannel(appContext)
        val str = (if (levelUp != null )
                appContext.getString(R.string.passive_notification_with_level, name, battles, levelUp)
            else if (expUp != null)
                appContext.getString(R.string.passive_notification_no_level, name, battles, expUp)
            else if (battles == 0)
                appContext.getString(R.string.feeling_lonely)
            else
                appContext.getString(R.string.passive_notification_no_exp, name, battles))
        val builder = NotificationCompat.Builder(appContext, APP_NAME)
            .setSmallIcon(R.drawable.wood_club)
            .setContentTitle(appContext.getString(R.string.app_name))
            .setContentText(str)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(TaskStackBuilder.create(appContext).run {
                addNextIntent(Intent(appContext, MainActivity::class.java))
                getPendingIntent(0, PendingIntent.FLAG_IMMUTABLE)
            })
            .setAutoCancel(true)
        with (NotificationManagerCompat.from(appContext)) {
            if (ActivityCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return@with
            }
            // we shouldn't need any different notification ID ; will automatically replace any existing notification
            notify(0, builder.build())
        }
    }

    fun clearNotification(appContext: Context) {
        NotificationManagerCompat.from(appContext).cancel(0)
    }

    class UserAgentInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (!Utils::apiUserAgent.isInitialized) {
                return chain.proceed(initialRequest)
            }
            val request = initialRequest.newBuilder()
                .addHeader("User-Agent", apiUserAgent)
                .build()
            return chain.proceed(request)
        }
    }

    class TokenInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (apiToken == null) {
                return chain.proceed(initialRequest)
            }
            val request = initialRequest.newBuilder()
                .addHeader("Authorization", "Bearer $apiToken")
                .build()
            return chain.proceed(request)
        }
    }

    class UriSuffixInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (!Utils::apiUriSuffix.isInitialized) {
                return chain.proceed(initialRequest)
            }
            val oldUrl = initialRequest.url.toString().split('?', limit = 2).toMutableList()
            oldUrl[0] = "${oldUrl[0]}$apiUriSuffix"
            val request = initialRequest.newBuilder()
                .url(oldUrl.joinToString("?"))
                .build()
            return chain.proceed(request)
        }
    }
}

suspend fun updateAvatarCache(appContext: Context): Boolean {
    val dir = appContext.cacheDir
    val response = Utils.retrofitService.getAvatars()
    if (!response.isSuccessful) {
        Utils.invalidateToken(appContext)
        return false
    }
    response.body()?.forEach { avatar ->
        if (!File(dir, "avatar_${avatar.id}.png").exists()) {
            // only download file if it doesn't exist locally
            // we could also use a history of when avatars were last downloaded, to update them if changed
            downloadToCache(avatar.uri, dir, avatar.id, Utils.apiToken)
        }
    }
    return true
}

suspend fun downloadToCache(
    imagePath: String,
    cacheDir: File,
    avatarId: Int,
    token: String?
) = withContext(Dispatchers.IO) {

    val fullUrl = buildAvatarUrl(imagePath)

    Log.d("AVATAR_DL", "Downloading avatar: $fullUrl")

    val connection = URL(fullUrl).openConnection()

    if (token != null) connection.addRequestProperty("Authorization", "Bearer $token")
    try {
        connection.connect()

        val cacheFile = File(cacheDir, "avatar_${avatarId}.png")

        connection.getInputStream().use { input ->
            cacheFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    } catch (_: FileNotFoundException) {
        Log.e("AVATAR_DL", "Avatar not found (404): $fullUrl")
    } catch (e: Exception) {
        Log.e("AVATAR_DL", "Avatar download error", e)
    }
}

fun buildAvatarUrl(imagePath: String): String {
    return if (imagePath.startsWith("http")) {
        imagePath
    } else {
        SITE_BASE_URL + imagePath
    }
}

@Composable
fun translateWithOptionalArg(resId: Int, args: Array<String?>): String {
    if (args.isEmpty() || args.any { it == null }) {
        return stringResource(resId)
    }
    @Suppress("UNCHECKED_CAST")
    return stringResource(resId, formatArgs = args as Array<out Any>)
}
