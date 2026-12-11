package com.umbender.clock.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.umbender.clock.ClockApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as ClockApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.rescheduleAllEnabled()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
