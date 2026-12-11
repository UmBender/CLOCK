package com.clockxtreme.alarm.data

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

class AlarmConverters {

    @TypeConverter
    fun fromRepeatDays(days: Set<Int>): String {
        return days.sorted().joinToString(",")
    }

    @TypeConverter
    fun toRepeatDays(value: String): Set<Int> {
        if (value.isBlank()) return emptySet()
        return value.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    @TypeConverter
    fun fromMissions(missions: List<MissionConfig>): String {
        val array = JSONArray()
        for (mission in missions) {
            val obj = JSONObject().apply {
                put("type", mission.type.name)
                put("difficulty", mission.difficulty.name)
                put("count", mission.count)
                put("barcodeValue", mission.barcodeValue)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toMissions(value: String): List<MissionConfig> {
        if (value.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(value)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = MissionType.valueOf(obj.getString("type"))
                    val difficulty = MissionDifficulty.valueOf(
                        obj.optString("difficulty", MissionDifficulty.MEDIUM.name)
                    )
                    val count = obj.optInt("count", MissionConfig.defaultCountFor(type))
                    val barcodeValue = obj.optString("barcodeValue", "")
                    add(
                        MissionConfig(
                            type = type,
                            difficulty = difficulty,
                            count = count.coerceAtLeast(1),
                            barcodeValue = barcodeValue
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }
}
