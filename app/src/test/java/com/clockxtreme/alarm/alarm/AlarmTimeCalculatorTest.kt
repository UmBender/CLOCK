package com.clockxtreme.alarm.alarm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AlarmTimeCalculatorTest {

    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun oneShotAlarmLaterTodaySchedulesSameDay() {
        val now = calendarMillis(2026, Calendar.DECEMBER, 2, 6, 30)
        val trigger = AlarmTimeCalculator.calculateNextTriggerMillis(
            hour = 7,
            minute = 15,
            repeatDays = emptySet(),
            nowMillis = now,
            timeZone = utc
        )
        val expected = calendarMillis(2026, Calendar.DECEMBER, 2, 7, 15)
        assertEquals(expected, trigger)
    }

    @Test
    fun oneShotAlarmEarlierThanNowSchedulesTomorrow() {
        val now = calendarMillis(2026, Calendar.DECEMBER, 2, 8, 0)
        val trigger = AlarmTimeCalculator.calculateNextTriggerMillis(
            hour = 7,
            minute = 0,
            repeatDays = emptySet(),
            nowMillis = now,
            timeZone = utc
        )
        val expected = calendarMillis(2026, Calendar.DECEMBER, 3, 7, 0)
        assertEquals(expected, trigger)
    }

    @Test
    fun repeatingAlarmSkipsToNextMatchingWeekday() {
        // 2026-12-02 is Wednesday
        val now = calendarMillis(2026, Calendar.DECEMBER, 2, 8, 0)
        val trigger = AlarmTimeCalculator.calculateNextTriggerMillis(
            hour = 7,
            minute = 0,
            repeatDays = setOf(Calendar.FRIDAY),
            nowMillis = now,
            timeZone = utc
        )
        val expected = calendarMillis(2026, Calendar.DECEMBER, 4, 7, 0)
        assertEquals(expected, trigger)
    }

    @Test
    fun formatTimeUntilShowsReadablePortugueseCountdown() {
        val now = 0L
        val twoHoursThirtyMin = (2 * 60 + 30) * 60_000L
        val formatted = AlarmTimeCalculator.formatTimeUntil(twoHoursThirtyMin, now)
        assertTrue(formatted.contains("2h"))
        assertTrue(formatted.contains("30min"))
    }

    private fun calendarMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(utc).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
