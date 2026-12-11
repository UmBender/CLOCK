package com.clockxtreme.alarm.missions.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.clockxtreme.alarm.data.MissionConfig
import com.clockxtreme.alarm.data.MissionType

@Composable
fun MissionHost(
    config: MissionConfig,
    onMissionCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (config.type) {
        MissionType.MATH -> MathMissionView(config, onMissionCompleted, modifier)
        MissionType.SHAKE -> ShakeMissionView(config, onMissionCompleted, modifier)
        MissionType.BARCODE -> BarcodeMissionView(config, onMissionCompleted, modifier)
        MissionType.CAPTCHA -> CaptchaMissionView(config, onMissionCompleted, modifier)
        MissionType.STEPS -> StepsMissionView(config, onMissionCompleted, modifier)
        MissionType.MEMORY -> MemoryMissionView(config, onMissionCompleted, modifier)
    }
}
