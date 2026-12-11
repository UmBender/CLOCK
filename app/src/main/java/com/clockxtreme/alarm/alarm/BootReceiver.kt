package com.clockxtreme.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.clockxtreme.alarm.ClockXtremeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as ClockXtremeApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.rescheduleAllEnabled()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
