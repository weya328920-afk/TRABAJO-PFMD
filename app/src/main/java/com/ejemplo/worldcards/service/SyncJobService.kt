package com.ejemplo.worldcards.service

import android.app.job.JobParameters
import android.app.job.JobService

class SyncJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        // TODO: Implementar lógica de sincronización en segundo plano
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return true
    }
}
