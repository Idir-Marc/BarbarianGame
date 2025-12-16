package arias.devnomadenatif.barbariangame

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class BackgroundPeriodicWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        Utils.load(applicationContext) // ensure access to API data
        if (!Utils.isLoggedIn()) {
            return Result.failure() // failure will prevent work repetition until it is set to run again
        }
        val response = Utils.retrofitService.getMyBarbarian()
        if (!response.isSuccessful) {
            return Result.failure()
        }
        val barbarian = response.body() ?: return Result.retry()
        Utils.profile?.also { profile ->
            if (barbarian.lastFightAt==null){
                return@also
            }
            if (barbarian.lastFightAt.time > profile.lastKnownFightTime) {
                val battles = battlesCount(profile)
                when (battles) {
                    null -> {
                        return Result.failure()
                    }
                    0 -> return@also
                }
                val lvlUp = if (barbarian.love > profile.level) barbarian.love - profile.level else null
                val expUp = if (barbarian.exp > profile.exp) barbarian.exp - profile.exp else null
                Utils.createOrUpdateNotification(applicationContext, barbarian.name, lvlUp, expUp, battles)
            } else {
                Utils.createOrUpdateNotification(applicationContext, barbarian.name, null, null, 0)
            }
        }
        return Result.success()
    }
}

suspend fun battlesCount(profile: UserProfile): Int? {
    val response = Utils.retrofitService.getMyFights()
    if (!response.isSuccessful) {
        return null
    }
    val list = response.body() ?: return null
    var i = 0
    for (fight in list) {
        if (fight.createdAt.time < profile.lastKnownFightTime) break
        i++
    }
    return i
}