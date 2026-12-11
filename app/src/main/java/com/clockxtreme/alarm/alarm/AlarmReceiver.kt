package com.clockxtreme.alarm.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.clockxtreme.alarm.ClockXtremeApp
import com.clockxtreme.alarm.ui.wakeup.WakeUpCheckActivity

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (alarmId == -1L) return

        when (intent.action) {
            ACTION_TRIGGER_ALARM -> {
                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    action = AlarmService.ACTION_START_ALARM
                    putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                }
                ContextCompat.startForegroundService(context, serviceIntent)
            }

            ACTION_WAKEUP_CHECK -> {
                val timeoutSeconds = intent.getIntExtra(
                    AlarmScheduler.EXTRA_WAKEUP_TIMEOUT_SECONDS,
                    60
                )
                triggerWakeUpCheck(context, alarmId, timeoutSeconds)
            }
        }
    }

    private fun triggerWakeUpCheck(context: Context, alarmId: Long, timeoutSeconds: Int) {
        val activityIntent = Intent(context, WakeUpCheckActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_WAKEUP_TIMEOUT_SECONDS, timeoutSeconds)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            WAKEUP_NOTIF_ID + alarmId.toInt(),
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ClockXtremeApp.WAKEUP_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Você ainda está acordado?")
            .setContentText("Confirme em ${timeoutSeconds}s ou o alarme tocará novamente!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(WAKEUP_NOTIF_ID, notification)

        runCatching { context.startActivity(activityIntent) }
    }

    companion object {
        const val ACTION_TRIGGER_ALARM = "com.clockxtreme.alarm.ACTION_TRIGGER_ALARM"
        const val ACTION_WAKEUP_CHECK = "com.clockxtreme.alarm.ACTION_WAKEUP_CHECK"
        const val WAKEUP_NOTIF_ID = 2002
    }
}
