package com.clockxtreme.alarm.ui.ringing

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.clockxtreme.alarm.ClockXtremeApp
import com.clockxtreme.alarm.alarm.AlarmScheduler
import com.clockxtreme.alarm.alarm.AlarmService
import com.clockxtreme.alarm.alarm.AlarmStateStore
import com.clockxtreme.alarm.data.AlarmEntity
import com.clockxtreme.alarm.data.MissionConfig
import com.clockxtreme.alarm.data.MissionType
import com.clockxtreme.alarm.missions.ui.MissionHost
import com.clockxtreme.alarm.ui.theme.ClockXtremeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmRingingActivity : ComponentActivity() {

    private var activeAlarm: AlarmEntity? = null
    private var missionsCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenWindow()

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val app = application as ClockXtremeApp

        lifecycleScope.launch {
            val loaded = app.repository.getAlarm(alarmId) ?: AlarmEntity(id = alarmId)
            activeAlarm = loaded
            setContent {
                ClockXtremeTheme {
                    AlarmRingingScreen(
                        alarm = loaded,
                        onStrobeActivated = { boostScreenBrightness() },
                        onAllMissionsCompleted = {
                            missionsCompleted = true
                            dismissAlarmService(loaded.id)
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        keyguardManager.requestDismissKeyguard(this, null)
    }

    private fun boostScreenBrightness() {
        val params = window.attributes
        params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        window.attributes = params
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val lockVolume = activeAlarm?.lockVolume ?: true
        if (lockVolume && (
                keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
                    keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                    keyCode == KeyEvent.KEYCODE_VOLUME_MUTE
                )
        ) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val alarm = activeAlarm
        if (!missionsCompleted && alarm != null && alarm.blockBackAndRelaunch && AlarmStateStore.isAlarmRinging(alarm.id)) {
            val relaunch = Intent(this, AlarmService::class.java).apply {
                action = AlarmService.ACTION_RELAUNCH_ACTIVITY
            }
            startService(relaunch)
        }
    }

    private fun dismissAlarmService(alarmId: Long) {
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_DISMISS_COMPLETED
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }
        startService(intent)
    }
}

@Composable
private fun AlarmRingingScreen(
    alarm: AlarmEntity,
    onStrobeActivated: () -> Unit,
    onAllMissionsCompleted: () -> Unit
) {
    BackHandler(enabled = alarm.blockBackAndRelaunch) { }

    val missions = remember(alarm) {
        alarm.missions.ifEmpty { listOf(MissionConfig(MissionType.MATH)) }
    }
    var currentMissionIndex by remember(alarm) { mutableIntStateOf(0) }
    var currentClockText by remember { mutableStateOf("") }
    var isStrobeActive by remember(alarm.id, alarm.strobeFlashEnabled) { mutableStateOf(false) }
    var strobeWhite by remember(alarm.id, alarm.strobeFlashEnabled) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        while (true) {
            currentClockText = formatter.format(Date())
            delay(1000L)
        }
    }

    LaunchedEffect(alarm.id, alarm.strobeFlashEnabled, alarm.strobeFlashDelaySeconds) {
        if (!alarm.strobeFlashEnabled) {
            isStrobeActive = false
            strobeWhite = false
            return@LaunchedEffect
        }
        val delayMs = alarm.strobeFlashDelaySeconds.coerceAtLeast(0) * 1000L
        if (delayMs > 0L) {
            delay(delayMs)
        }
        isStrobeActive = true
        onStrobeActivated()
        while (true) {
            repeat(6) {
                strobeWhite = !strobeWhite
                delay(200L)
            }
            strobeWhite = false
            delay(400L)
        }
    }

    val currentMission = missions[currentMissionIndex]

    val backgroundColor = when {
        !isStrobeActive -> MaterialTheme.colorScheme.background
        strobeWhite -> Color.White
        else -> Color.Black
    }
    val clockColor = when {
        !isStrobeActive -> MaterialTheme.colorScheme.primary
        strobeWhite -> Color.Black
        else -> Color.White
    }
    val headerTextColor = when {
        !isStrobeActive -> MaterialTheme.colorScheme.onBackground
        strobeWhite -> Color.Black
        else -> Color.White
    }
    val secondaryTextColor = when {
        !isStrobeActive -> MaterialTheme.colorScheme.onSurfaceVariant
        strobeWhite -> Color(0xFF222222)
        else -> Color(0xFFDDDDDD)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = currentClockText.ifEmpty { alarm.formattedTime() },
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = clockColor
            )
            if (alarm.label.isNotBlank()) {
                Text(
                    text = alarm.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = secondaryTextColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tarefa ${currentMissionIndex + 1} de ${missions.size}: ${currentMission.type.displayName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = headerTextColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (currentMissionIndex.toFloat() / missions.size).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "O alarme só será desligado após concluir todas as tarefas.",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryTextColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (isStrobeActive) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                } else {
                    Color.Transparent
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (isStrobeActive) 16.dp else 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MissionHost(
                        config = currentMission,
                        onMissionCompleted = {
                            if (currentMissionIndex + 1 >= missions.size) {
                                onAllMissionsCompleted()
                            } else {
                                currentMissionIndex += 1
                            }
                        }
                    )
                }
            }
        }
    }
}
