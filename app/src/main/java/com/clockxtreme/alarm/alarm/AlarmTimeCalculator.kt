package com.clockxtreme.alarm.alarm

import java.util.Calendar
import java.util.TimeZone

object AlarmTimeCalculator {

    fun calculateNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDays: Set<Int>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val candidate = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (repeatDays.isEmpty()) {
            if (candidate.timeInMillis <= nowMillis) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
            }
            return candidate.timeInMillis
        }

        for (dayOffset in 0..7) {
            val testCal = (candidate.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val dayOfWeek = testCal.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek in repeatDays && testCal.timeInMillis > nowMillis) {
                return testCal.timeInMillis
            }
        }

        candidate.add(Calendar.DAY_OF_YEAR, 1)
        return candidate.timeInMillis
    }

    fun formatTimeUntil(triggerMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMillis = (triggerMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = (diffMillis + 59_999L) / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60

        return buildString {
            append("Toca em ")
            if (days > 0) append("${days}d ")
            if (hours > 0) append("${hours}h ")
            append("${minutes}min")
        }.trim()
    }
}
