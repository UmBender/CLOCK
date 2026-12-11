package com.clockxtreme.alarm.alarm

import android.content.Context
import android.net.Uri
import androidx.annotation.RawRes
import com.clockxtreme.alarm.R

data class BuiltInAlarmSound(
    val id: String,
    val displayName: String,
    val description: String,
    @RawRes val rawResId: Int
) {
    val uriString: String get() = "$SCHEME$id"

    companion object {
        const val SCHEME = "builtin://"
    }
}

object AlarmSoundCatalog {
    val heavySounds: List<BuiltInAlarmSound> = listOf(
        BuiltInAlarmSound(
            id = "siren_nuclear",
            displayName = "Sirene Nuclear",
            description = "Alerta aéreo distorcido no volume máximo desde o início",
            rawResId = R.raw.alarm_siren_nuclear
        ),
        BuiltInAlarmSound(
            id = "industrial_horn",
            displayName = "Buzina Industrial",
            description = "Buzina pesada de navio/fábrica com grave agressivo",
            rawResId = R.raw.alarm_industrial_horn
        ),
        BuiltInAlarmSound(
            id = "submarine_klaxon",
            displayName = "Klaxon Submarino",
            description = "Alarme militar metálico de emergência",
            rawResId = R.raw.alarm_submarine_klaxon
        ),
        BuiltInAlarmSound(
            id = "emergency_pierce",
            displayName = "Alerta Extremo",
            description = "Pulsos agudos de alta penetração auditiva",
            rawResId = R.raw.alarm_emergency_pierce
        ),
        BuiltInAlarmSound(
            id = "heavy_metal",
            displayName = "Metal Pesado",
            description = "Riff de guitarra distorcida + bateria pesada a 150 BPM",
            rawResId = R.raw.alarm_heavy_metal
        )
    )

    val DEFAULT_SOUND_URI: String = heavySounds.first().uriString
    val DEFAULT_SOUND_NAME: String = heavySounds.first().displayName

    fun isBuiltIn(uriString: String?): Boolean {
        return !uriString.isNullOrBlank() && uriString.startsWith(BuiltInAlarmSound.SCHEME)
    }

    fun findByUri(uriString: String?): BuiltInAlarmSound? {
        if (!isBuiltIn(uriString)) return null
        val id = uriString!!.removePrefix(BuiltInAlarmSound.SCHEME)
        return heavySounds.find { it.id == id }
    }

    fun resolveToAndroidUri(context: Context, uriString: String?): Uri? {
        if (uriString.isNullOrBlank()) return null
        val builtIn = findByUri(uriString)
        if (builtIn != null) {
            return Uri.parse("android.resource://${context.packageName}/${builtIn.rawResId}")
        }
        return Uri.parse(uriString)
    }
}
