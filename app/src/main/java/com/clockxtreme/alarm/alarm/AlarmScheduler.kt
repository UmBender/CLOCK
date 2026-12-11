package com.clockxtreme.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.clockxtreme.alarm.MainActivity
import com.clockxtreme.alarm.data.AlarmEntity

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAlarm(alarm: AlarmEntity): Long {
        val triggerAt = AlarmTimeCalculator.calculateNextTriggerMillis(
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDays = alarm.repeatDays
        )
        scheduleExactAt(alarm.id, triggerAt)
        return triggerAt
    }

    fun triggerAlarmImmediately(alarmId: Long) {
        val intent = Intent(context, AlarmService::class.java).apply {
            action = AlarmService.ACTION_START_ALARM
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    private fun scheduleExactAt(alarmId: Long, triggerAtMillis: Long) {
        val alarmPendingIntent = buildAlarmPendingIntent(alarmId)
        val showIntent = PendingIntent.getActivity(
            context,
            alarmId.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
        try {
            alarmManager.setAlarmClock(clockInfo, alarmPendingIntent)
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                alarmPendingIntent
            )
        }
    }

    fun cancelAlarm(alarmId: Long) {
        alarmManager.cancel(buildAlarmPendingIntent(alarmId))
    }

    fun scheduleWakeUpCheck(alarm: AlarmEntity) {
        if (!alarm.wakeUpCheckEnabled) return
        val delayMillis = alarm.wakeUpCheckDelayMinutes.coerceAtLeast(1) * 60_000L
        val triggerAt = System.currentTimeMillis() + delayMillis
        val pendingIntent = buildWakeUpPendingIntent(alarm.id, alarm.wakeUpCheckTimeoutSeconds)

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    fun cancelWakeUpCheck(alarmId: Long) {
        alarmManager.cancel(buildWakeUpPendingIntent(alarmId, 60))
    }

    private fun buildAlarmPendingIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildWakeUpPendingIntent(alarmId: Long, timeoutSeconds: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_WAKEUP_CHECK
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_WAKEUP_TIMEOUT_SECONDS, timeoutSeconds)
        }
        return PendingIntent.getBroadcast(
            context,
            WAKEUP_REQUEST_OFFSET + alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_WAKEUP_TIMEOUT_SECONDS = "extra_wakeup_timeout_seconds"
        private const val WAKEUP_REQUEST_OFFSET = 500_000
    }
}
