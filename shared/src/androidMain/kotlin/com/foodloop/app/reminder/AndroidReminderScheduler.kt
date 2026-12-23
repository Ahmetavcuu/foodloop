package com.foodloop.app.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.foodloop.app.data.Product
import java.util.concurrent.TimeUnit

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {

    override fun schedule(product: Product, premium: Boolean) {
        val workManager = WorkManager.getInstance(context)
        remindersFor(product, premium).forEach { reminder ->
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(reminder.delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        ReminderWorker.KEY_ID to reminder.id,
                        ReminderWorker.KEY_TITLE to reminder.title,
                        ReminderWorker.KEY_BODY to reminder.body,
                    )
                )
                .build()
            workManager.enqueueUniqueWork(reminder.id, ExistingWorkPolicy.REPLACE, request)
        }
    }

    override fun cancel(productId: Long) {
        val workManager = WorkManager.getInstance(context)
        reminderIds(productId).forEach { workManager.cancelUniqueWork(it) }
    }
}
