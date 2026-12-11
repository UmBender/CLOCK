package com.clockxtreme.alarm.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clockxtreme.alarm.ClockXtremeApp
import com.clockxtreme.alarm.data.AlarmEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ClockXtremeApp
    private val repository = app.repository
    private val scheduler = app.scheduler

    val alarms: StateFlow<List<AlarmEntity>> = repository.alarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun canScheduleExactAlarms(): Boolean = scheduler.canScheduleExactAlarms()

    fun saveAlarm(alarm: AlarmEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveAlarm(alarm)
            onSaved()
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAlarm(alarm, enabled)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
        }
    }

    fun testAlarmNow(alarm: AlarmEntity) {
        viewModelScope.launch {
            val savedId = if (alarm.id == 0L) {
                repository.saveAlarm(alarm)
            } else {
                repository.saveAlarm(alarm)
            }
            scheduler.triggerAlarmImmediately(savedId)
        }
    }

    suspend fun loadAlarm(id: Long): AlarmEntity? = repository.getAlarm(id)
}
