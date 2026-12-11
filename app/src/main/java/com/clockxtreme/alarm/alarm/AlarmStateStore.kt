package com.clockxtreme.alarm.alarm

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AlarmStateStore {
    private val _activeAlarmId = MutableStateFlow<Long?>(null)
    val activeAlarmId: StateFlow<Long?> = _activeAlarmId.asStateFlow()

    fun setActiveAlarm(alarmId: Long?) {
        _activeAlarmId.value = alarmId
    }

    fun isAlarmRinging(alarmId: Long? = null): Boolean {
        val current = _activeAlarmId.value ?: return false
        return alarmId == null || current == alarmId
    }
}
