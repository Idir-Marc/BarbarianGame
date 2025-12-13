package com.nerjal.barbariangame

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class BackgroundPeriodicWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        Utils.load(applicationContext) // ensure access to API data
        if (Utils.apiToken == null) {
            return Result.failure() // failure will prevent work repetition until it is set to run again
        }
        //TODO this
        return Result.success()
    }
}