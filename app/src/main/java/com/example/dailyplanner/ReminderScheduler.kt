package com.example.dailyplanner

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object ReminderScheduler {
    fun schedule(context: Context, title: String, at: Long) {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra("title", title)
        val request = (title + at).hashCode()
        val pending = PendingIntent.getBroadcast(context, request, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= 23) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        else alarm.set(AlarmManager.RTC_WAKEUP, at, pending)
    }
}
