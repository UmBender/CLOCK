package com.clockxtreme.alarm

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import com.clockxtreme.alarm.alarm.AlarmScheduler
import com.clockxtreme.alarm.data.AlarmDatabase
import com.clockxtreme.alarm.data.AlarmRepository

class ClockXtremeApp : Application() {

    lateinit var database: AlarmDatabase
        private set

    lateinit var repository: AlarmRepository
        private set

    lateinit var scheduler: AlarmScheduler
        private set

    override fun onCreate() {
        super.onCreate()
        database = AlarmDatabase.getInstance(this)
        scheduler = AlarmScheduler(this)
        repository = AlarmRepository(database.alarmDao(), scheduler)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return

        val alarmChannel = NotificationChannel(
            ALARM_CHANNEL_ID,
            "Alarmes Ativos",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notificações em tela cheia para alarmes tocando"
            setBypassDnd(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            setSound(null, AudioAttributes.Builder().build())
            enableVibration(false)
        }

        val wakeUpChannel = NotificationChannel(
            WAKEUP_CHANNEL_ID,
            "Verificação de Despertar",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Confirmação pós-despertar para garantir que você não voltou a dormir"
            setBypassDnd(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(wakeUpChannel)
    }

    companion object {
        const val ALARM_CHANNEL_ID = "clockxtreme_alarm_channel"
        const val WAKEUP_CHANNEL_ID = "clockxtreme_wakeup_channel"
    }
}
