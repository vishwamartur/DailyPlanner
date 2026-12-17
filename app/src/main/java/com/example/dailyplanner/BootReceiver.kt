package com.example.dailyplanner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Widget data is persisted locally; widget refreshes when Android next updates it.
        PlannerWidgetProvider.refresh(context)
    }
}
