package com.example.birthdayreminder

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class BirthdayReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        runBlocking {
            checkAndNotify()
        }
        return Result.success()
    }

    private suspend fun checkAndNotify() {
        val tomorrow = LocalDate.now().plusDays(1)
        val database = BirthdayDatabase.getDatabase(applicationContext)
        val birthdays = database.birthdayDao().getAllBirthdaysOnce()
        
        val tomorrowBirthdays = birthdays.filter {
            isBirthdayTomorrow(it, tomorrow)
        }

        if (tomorrowBirthdays.isNotEmpty()) {
            val names = tomorrowBirthdays.joinToString("، ") { it.name }
            NotificationUtils.sendNotification(applicationContext, "تولد فردا!", "تولد $names فردا است.")
        }
    }
    
    private fun isBirthdayTomorrow(b: Birthday, date: LocalDate): Boolean {
        return b.month == date.monthValue && b.day == date.dayOfMonth
    }
}
