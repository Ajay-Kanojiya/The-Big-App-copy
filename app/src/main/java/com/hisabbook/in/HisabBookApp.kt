package com.hisabbook.`in`

import android.app.Application
import androidx.work.*
import com.hisabbook.`in`.invoices.InvoiceWorker
import java.util.concurrent.TimeUnit

class HisabBookApp : Application() {

    override fun onCreate() {
        super.onCreate()
        setupRecurringWork()
    }

    private fun setupRecurringWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val repeatingRequest = PeriodicWorkRequestBuilder<InvoiceWorker>(
            30, TimeUnit.DAYS // Approximate a month
        ).setConstraints(constraints).build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "monthly_invoice_worker",
            ExistingPeriodicWorkPolicy.KEEP, // Keep the existing work if it's already scheduled
            repeatingRequest
        )
    }
}
