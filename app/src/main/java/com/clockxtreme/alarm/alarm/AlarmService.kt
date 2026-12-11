package com.clockxtreme.alarm.alarm

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.clockxtreme.alarm.ClockXtremeApp
import com.clockxtreme.alarm.R
import com.clockxtreme.alarm.data.AlarmEntity
import com.clockxtreme.alarm.ui.ringing.AlarmRingingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AlarmService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var volumeJob: Job? = null
    private var currentAlarm: AlarmEntity? = null
    private var previousAlarmVolume: Int? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_ALARM -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                if (alarmId != -1L) {
                    startAlarmFlow(alarmId)
                }
            }

            ACTION_RELAUNCH_ACTIVITY -> {
                val active = currentAlarm
                if (active != null && active.blockBackAndRelaunch) {
                    launchRingingActivity(active.id)
                }
            }

            ACTION_DISMISS_COMPLETED -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                if (currentAlarm == null || currentAlarm?.id == alarmId) {
                    completeAndStop()
                }
            }
        }
        return START_STICKY
    }

    private fun startAlarmFlow(alarmId: Long) {
        val app = application as ClockXtremeApp
        serviceScope.launch(Dispatchers.IO) {
            val alarm = app.repository.getAlarm(alarmId) ?: AlarmEntity(id = alarmId)
            currentAlarm = alarm
            AlarmStateStore.setActiveAlarm(alarm.id)

            launch(Dispatchers.Main) {
                acquireWakeLock()
                val notification = buildForegroundNotification(alarm)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                startAudioAndVolumeControl(alarm)
                if (alarm.vibrate) {
                    startVibration()
                }
                launchRingingActivity(alarm.id)
            }
        }
    }

    private fun buildForegroundNotification(alarm: AlarmEntity): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            alarm.id.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = alarm.label.ifBlank { "Alarme ${alarm.formattedTime()}" }
        val missionSummary = if (alarm.missions.isEmpty()) {
            "Conclua a tarefa para desligar"
        } else {
            "Missões pendentes: ${alarm.missions.joinToString(" + ") { it.type.displayName }}"
        }

        return NotificationCompat.Builder(this, ClockXtremeApp.ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sundial)
            .setContentTitle(title)
            .setContentText(missionSummary)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .build()
    }

    private fun launchRingingActivity(alarmId: Long) {
        val intent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
        }
        startActivity(intent)
    }

    private fun startAudioAndVolumeControl(alarm: AlarmEntity) {
        stopAudio()

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxStreamVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
        if (previousAlarmVolume == null) {
            previousAlarmVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        }

        val targetMaxVol = ((maxStreamVol * alarm.maxVolumePercent.coerceIn(10, 100)) / 100f)
            .roundToInt()
            .coerceIn(1, maxStreamVol)

        val preferredUri = resolveRingtoneUri(alarm.ringtoneUri)
        val fallbackUri = defaultSystemAlarmUri()

        mediaPlayer = createAndStartMediaPlayer(preferredUri)
            ?: createAndStartMediaPlayer(fallbackUri)

        volumeJob?.cancel()
        volumeJob = serviceScope.launch {
            val rampSeconds = alarm.gradualVolumeSeconds.coerceAtLeast(0)
            val startTime = System.currentTimeMillis()
            val startVol = if (rampSeconds > 0) (targetMaxVol * 0.15f).roundToInt().coerceAtLeast(1) else targetMaxVol

            setStreamVolumeSafe(audioManager, startVol)

            while (isActive) {
                val elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000f
                val desiredVol = if (rampSeconds > 0 && elapsedSeconds < rampSeconds) {
                    val progress = (elapsedSeconds / rampSeconds).coerceIn(0f, 1f)
                    (startVol + (targetMaxVol - startVol) * progress).roundToInt().coerceIn(1, maxStreamVol)
                } else {
                    targetMaxVol
                }

                if (alarm.lockVolume || (rampSeconds > 0 && elapsedSeconds <= rampSeconds + 1f)) {
                    val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
                    if (currentVol < desiredVol || (alarm.lockVolume && currentVol != desiredVol)) {
                        setStreamVolumeSafe(audioManager, desiredVol)
                    }
                }
                delay(400L)
            }
        }
    }

    private fun createAndStartMediaPlayer(uri: Uri): MediaPlayer? {
        return runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmService, uri)
                isLooping = true
                prepare()
                start()
            }
        }.getOrNull()
    }

    private fun setStreamVolumeSafe(audioManager: AudioManager, volume: Int) {
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, volume, 0)
        } catch (_: SecurityException) {
            // Device policy or DND restriction
        }
    }

    private fun resolveRingtoneUri(customUri: String?): Uri {
        return AlarmSoundCatalog.resolveToAndroidUri(this, customUri)
            ?: defaultSystemAlarmUri()
    }

    private fun defaultSystemAlarmUri(): Uri {
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 800, 400, 800, 400)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ClockXtreme::AlarmWakeLock"
        ).apply {
            acquire(30 * 60 * 1000L)
        }
    }

    private fun completeAndStop() {
        val finishedAlarm = currentAlarm
        val app = application as ClockXtremeApp

        stopAudio()
        vibrator?.cancel()
        releaseWakeLock()
        AlarmStateStore.setActiveAlarm(null)
        currentAlarm = null

        if (finishedAlarm != null) {
            serviceScope.launch(Dispatchers.IO) {
                if (finishedAlarm.repeatDays.isNotEmpty()) {
                    app.scheduler.scheduleAlarm(finishedAlarm)
                } else {
                    val stored = app.repository.getAlarm(finishedAlarm.id)
                    if (stored != null) {
                        app.repository.toggleAlarm(stored, false)
                    }
                }
                if (finishedAlarm.wakeUpCheckEnabled) {
                    app.scheduler.scheduleWakeUpCheck(finishedAlarm)
                }
            }
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopAudio() {
        volumeJob?.cancel()
        volumeJob = null

        mediaPlayer?.run {
            runCatching {
                if (isPlaying) stop()
                release()
            }
        }
        mediaPlayer = null

        previousAlarmVolume?.let { prev ->
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            setStreamVolumeSafe(audioManager, prev)
            previousAlarmVolume = null
        }
    }

    private fun releaseWakeLock() {
        if (wakeLock?.isHeld == true) {
            runCatching { wakeLock?.release() }
        }
        wakeLock = null
    }

    override fun onDestroy() {
        stopAudio()
        vibrator?.cancel()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.clockxtreme.alarm.ACTION_START_ALARM"
        const val ACTION_RELAUNCH_ACTIVITY = "com.clockxtreme.alarm.ACTION_RELAUNCH_ACTIVITY"
        const val ACTION_DISMISS_COMPLETED = "com.clockxtreme.alarm.ACTION_DISMISS_COMPLETED"
        private const val NOTIFICATION_ID = 1001
    }
}
