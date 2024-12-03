package com.jzheng.timer.tools

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.jzheng.timer.R
import com.jzheng.timer.data.Constants.DAYS_IN_WEEK
import com.jzheng.timer.data.Constants.HOURS_IN_DAY
import com.jzheng.timer.data.HostManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

class DailyWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        dayCountPlusPlus(applicationContext)
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            // Calculate initial delay until 4am
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                if (HOURS_IN_DAY == 24L) set(Calendar.HOUR_OF_DAY, 4)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now)) add(Calendar.HOUR_OF_DAY, HOURS_IN_DAY.toInt())
            }
            val initialDelay = target.timeInMillis - now.timeInMillis

            val request = PeriodicWorkRequestBuilder<DailyWorker>(HOURS_IN_DAY, TimeUnit.HOURS)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "DayCountUpdate",
                    ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                    request
                )
        }
    }
}

fun dayCountPlusPlus(context: Context) {
    val currentCount = MyPreferenceManager.getInt(context, context.getString(R.string.day_count), 1)
    val newDayCount = when (currentCount) {
        1 -> if (MyPreferenceManager.getBoolean(
                context,
                context.getString(R.string.survey1_completed),
                false
            )
        ) {
            2
        } else currentCount

        DAYS_IN_WEEK + 1 -> if (MyPreferenceManager.getBoolean(
                context,
                context.getString(R.string.survey2_completed),
                false
            )
        ) {
            currentCount + 1
        } else currentCount

        DAYS_IN_WEEK * 2 + 1 -> if (MyPreferenceManager.getBoolean(
                context,
                context.getString(R.string.tutorial_completed),
                false
            )
        ) {
            currentCount + 1
        } else currentCount

        else -> minOf(currentCount + 1, DAYS_IN_WEEK * 3 + 1)
    }

    MyPreferenceManager.setInt(context, context.getString(R.string.day_count), newDayCount)


    val userId = MyPreferenceManager.getString(context, "UID", "")
    val uidValid = MyPreferenceManager.getBoolean(context, "UID_valid", false)
    val host = HostManager.getHost(context)

    if (uidValid) {
        UserStateTracker.saveValue(
            userId,
            host,
            context.getString(R.string.day_count),
            newDayCount
        )
    }
    // Example usage

}


