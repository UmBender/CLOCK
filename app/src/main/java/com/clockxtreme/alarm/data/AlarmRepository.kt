package com.clockxtreme.alarm.data

import com.clockxtreme.alarm.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow

class AlarmRepository(
    private val dao: AlarmDao,
    private val scheduler: AlarmScheduler
) {
    val alarms: Flow<List<AlarmEntity>> = dao.observeAll()

    suspend fun getAlarm(id: Long): AlarmEntity? = dao.getById(id)

    suspend fun saveAlarm(alarm: AlarmEntity): Long {
        val savedId = if (alarm.id == 0L) {
            dao.insert(alarm)
        } else {
            dao.update(alarm)
            alarm.id
        }
        val persisted = alarm.copy(id = savedId)
        if (persisted.enabled) {
            scheduler.scheduleAlarm(persisted)
        } else {
            scheduler.cancelAlarm(persisted.id)
        }
        return savedId
    }

    suspend fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        val updated = alarm.copy(enabled = enabled)
        dao.update(updated)
        if (enabled) {
            scheduler.scheduleAlarm(updated)
        } else {
            scheduler.cancelAlarm(updated.id)
        }
    }

    suspend fun deleteAlarm(alarm: AlarmEntity) {
        scheduler.cancelAlarm(alarm.id)
        scheduler.cancelWakeUpCheck(alarm.id)
        dao.delete(alarm)
    }

    suspend fun rescheduleAllEnabled() {
        dao.getEnabledAlarms().forEach { alarm ->
            scheduler.scheduleAlarm(alarm)
        }
    }
}
