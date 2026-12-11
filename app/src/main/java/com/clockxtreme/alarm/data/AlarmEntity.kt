package com.clockxtreme.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.clockxtreme.alarm.alarm.AlarmSoundCatalog

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val hour: Int = 7,
    val minute: Int = 0,
    val label: String = "",
    val enabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet(),
    val missions: List<MissionConfig> = listOf(MissionConfig(MissionType.MATH)),
    val ringtoneUri: String? = AlarmSoundCatalog.DEFAULT_SOUND_URI,
    val ringtoneName: String = AlarmSoundCatalog.DEFAULT_SOUND_NAME,
    val vibrate: Boolean = true,
    val gradualVolumeSeconds: Int = 0,
    val maxVolumePercent: Int = 100,
    val lockVolume: Boolean = true,
    val blockBackAndRelaunch: Boolean = true,
    val strobeFlashEnabled: Boolean = false,
    val strobeFlashDelaySeconds: Int = 15,
    val wakeUpCheckEnabled: Boolean = true,
    val wakeUpCheckDelayMinutes: Int = 5,
    val wakeUpCheckTimeoutSeconds: Int = 60
) {
    fun formattedTime(): String = "%02d:%02d".format(hour, minute)
}
