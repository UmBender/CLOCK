package com.clockxtreme.alarm.ui.editor

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clockxtreme.alarm.alarm.AlarmSoundCatalog
import com.clockxtreme.alarm.data.AlarmEntity
import com.clockxtreme.alarm.data.MissionConfig
import com.clockxtreme.alarm.data.MissionDifficulty
import com.clockxtreme.alarm.data.MissionType
import com.clockxtreme.alarm.missions.ui.BarcodeScannerBox
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorScreen(
    initialAlarm: AlarmEntity,
    onSave: (AlarmEntity) -> Unit,
    onTestNow: (AlarmEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var hour by remember(initialAlarm) { mutableIntStateOf(initialAlarm.hour) }
    var minute by remember(initialAlarm) { mutableIntStateOf(initialAlarm.minute) }
    var label by remember(initialAlarm) { mutableStateOf(initialAlarm.label) }
    var repeatDays by remember(initialAlarm) { mutableStateOf(initialAlarm.repeatDays) }
    var missions by remember(initialAlarm) {
        mutableStateOf(
            initialAlarm.missions.ifEmpty { listOf(MissionConfig(MissionType.MATH)) }
        )
    }
    var ringtoneUri by remember(initialAlarm) { mutableStateOf(initialAlarm.ringtoneUri) }
    var ringtoneName by remember(initialAlarm) { mutableStateOf(initialAlarm.ringtoneName) }
    var vibrate by remember(initialAlarm) { mutableStateOf(initialAlarm.vibrate) }
    var gradualVolumeSeconds by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm.gradualVolumeSeconds)
    }
    var maxVolumePercent by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm.maxVolumePercent)
    }
    var lockVolume by remember(initialAlarm) { mutableStateOf(initialAlarm.lockVolume) }
    var blockBackAndRelaunch by remember(initialAlarm) {
        mutableStateOf(initialAlarm.blockBackAndRelaunch)
    }
    var strobeFlashEnabled by remember(initialAlarm) {
        mutableStateOf(initialAlarm.strobeFlashEnabled)
    }
    var strobeFlashDelaySeconds by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm.strobeFlashDelaySeconds)
    }
    var wakeUpCheckEnabled by remember(initialAlarm) {
        mutableStateOf(initialAlarm.wakeUpCheckEnabled)
    }
    var wakeUpCheckDelayMinutes by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm.wakeUpCheckDelayMinutes)
    }
    var wakeUpCheckTimeoutSeconds by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm.wakeUpCheckTimeoutSeconds)
    }

    var showBarcodeRegisterDialog by remember { mutableStateOf(false) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPreviewPlaying by remember { mutableStateOf(false) }

    fun stopSoundPreview() {
        previewPlayer?.run {
            runCatching {
                if (isPlaying) stop()
                release()
            }
        }
        previewPlayer = null
        isPreviewPlaying = false
    }

    fun startSoundPreview(uriString: String?) {
        stopSoundPreview()
        val resolved = AlarmSoundCatalog.resolveToAndroidUri(context, uriString)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        val player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, resolved)
                isLooping = true
                prepare()
                start()
            }
        }.getOrNull()
        if (player != null) {
            previewPlayer = player
            isPreviewPlaying = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopSoundPreview()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { selectedUri: Uri? ->
        if (selectedUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    selectedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            ringtoneUri = selectedUri.toString()
            ringtoneName = queryFileName(context, selectedUri) ?: "Áudio personalizado"
        }
    }

    fun buildAlarm(): AlarmEntity = initialAlarm.copy(
        hour = hour,
        minute = minute,
        label = label.trim(),
        enabled = true,
        repeatDays = repeatDays,
        missions = missions.ifEmpty { listOf(MissionConfig(MissionType.MATH)) },
        ringtoneUri = ringtoneUri,
        ringtoneName = ringtoneName,
        vibrate = vibrate,
        gradualVolumeSeconds = gradualVolumeSeconds,
        maxVolumePercent = maxVolumePercent,
        lockVolume = lockVolume,
        blockBackAndRelaunch = blockBackAndRelaunch,
        strobeFlashEnabled = strobeFlashEnabled,
        strobeFlashDelaySeconds = strobeFlashDelaySeconds,
        wakeUpCheckEnabled = wakeUpCheckEnabled,
        wakeUpCheckDelayMinutes = wakeUpCheckDelayMinutes,
        wakeUpCheckTimeoutSeconds = wakeUpCheckTimeoutSeconds
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (initialAlarm.id == 0L) "Novo Alarme" else "Editar Alarme",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    TextButton(onClick = { onSave(buildAlarm()) }) {
                        Text("SALVAR", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Picker Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeWheelUnit(
                        label = "Hora",
                        value = hour,
                        onIncrement = { hour = (hour + 1) % 24 },
                        onDecrement = { hour = (hour + 23) % 24 }
                    )
                    Text(
                        text = ":",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    TimeWheelUnit(
                        label = "Minuto",
                        value = minute,
                        onIncrement = { minute = (minute + 1) % 60 },
                        onDecrement = { minute = (minute + 59) % 60 }
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Nome do alarme (ex: Acordar para trabalhar)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Repeat Days
            Column {
                Text("Repetir", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                val daysList = listOf(
                    Calendar.SUNDAY to "D",
                    Calendar.MONDAY to "S",
                    Calendar.TUESDAY to "T",
                    Calendar.WEDNESDAY to "Q",
                    Calendar.THURSDAY to "Q",
                    Calendar.FRIDAY to "S",
                    Calendar.SATURDAY to "S"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    daysList.forEach { (dayConst, shortLabel) ->
                        val selected = dayConst in repeatDays
                        FilterChip(
                            selected = selected,
                            onClick = {
                                repeatDays = if (selected) repeatDays - dayConst else repeatDays + dayConst
                            },
                            label = { Text(shortLabel) }
                        )
                    }
                }
            }

            // Missions Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Missões Obrigatórias (selecione 1 ou mais)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "O alarme não irá parar até você concluir todas as tarefas marcadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                MissionType.entries.forEach { type ->
                    val existing = missions.find { it.type == type }
                    val isSelected = existing != null

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        missions = if (checked) {
                                            missions + MissionConfig(type = type)
                                        } else {
                                            val remaining = missions.filterNot { it.type == type }
                                            remaining.ifEmpty { missions }
                                        }
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(type.displayName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        type.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (existing != null) {
                                Spacer(modifier = Modifier.height(8.dp))

                                if (type != MissionType.BARCODE) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = when (type) {
                                                MissionType.MATH -> "Quantidade de contas"
                                                MissionType.SHAKE -> "Número de sacudidas"
                                                MissionType.CAPTCHA -> "Quantidade de códigos"
                                                MissionType.STEPS -> "Número de passos"
                                                MissionType.MEMORY -> "Rodadas"
                                                MissionType.BARCODE -> "Scans"
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    val step = if (type == MissionType.SHAKE || type == MissionType.STEPS) 5 else 1
                                                    val updated = existing.copy(
                                                        count = (existing.count - step).coerceAtLeast(1)
                                                    )
                                                    missions = missions.map { if (it.type == type) updated else it }
                                                }
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Diminuir")
                                            }
                                            Text(
                                                text = existing.count.toString(),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                            IconButton(
                                                onClick = {
                                                    val step = if (type == MissionType.SHAKE || type == MissionType.STEPS) 5 else 1
                                                    val updated = existing.copy(
                                                        count = (existing.count + step).coerceAtMost(200)
                                                    )
                                                    missions = missions.map { if (it.type == type) updated else it }
                                                }
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Aumentar")
                                            }
                                        }
                                    }
                                }

                                if (type in setOf(MissionType.MATH, MissionType.SHAKE, MissionType.CAPTCHA, MissionType.MEMORY)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MissionDifficulty.entries.forEach { diff ->
                                            FilterChip(
                                                selected = existing.difficulty == diff,
                                                onClick = {
                                                    val updated = existing.copy(difficulty = diff)
                                                    missions = missions.map { if (it.type == type) updated else it }
                                                },
                                                label = { Text(diff.displayName) }
                                            )
                                        }
                                    }
                                }

                                if (type == MissionType.BARCODE) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (existing.barcodeValue.isBlank()) {
                                                "Qualquer código (ou cadastre um)"
                                            } else {
                                                "Código salvo: ${existing.barcodeValue}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(onClick = { showBarcodeRegisterDialog = true }) {
                                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Cadastrar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Heavy Built-in Sounds & Custom MP3 Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Som do Alarme (Pesados ou MP3)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ringtoneName.ifBlank { "Toque padrão do sistema" },
                                fontWeight = FontWeight.Medium
                            )
                            val builtInSelected = AlarmSoundCatalog.findByUri(ringtoneUri)
                            Text(
                                text = when {
                                    builtInSelected != null -> builtInSelected.description
                                    ringtoneUri.isNullOrBlank() -> "Toque padrão do Android"
                                    else -> "Arquivo selecionado do dispositivo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isPreviewPlaying) {
                                    stopSoundPreview()
                                } else {
                                    startSoundPreview(ringtoneUri)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isPreviewPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (isPreviewPlaying) "Parar prévia" else "Ouvir prévia",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (!ringtoneUri.isNullOrBlank()) {
                            IconButton(
                                onClick = {
                                    stopSoundPreview()
                                    ringtoneUri = null
                                    ringtoneName = ""
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Usar toque padrão"
                                )
                            }
                        }
                    }

                    Text(
                        text = "Sons pesados integrados (começam alto):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AlarmSoundCatalog.heavySounds.forEach { sound ->
                            val selected = ringtoneUri == sound.uriString
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    ringtoneUri = sound.uriString
                                    ringtoneName = sound.displayName
                                    gradualVolumeSeconds = 0
                                    if (isPreviewPlaying) {
                                        startSoundPreview(sound.uriString)
                                    }
                                },
                                label = { Text(sound.displayName) }
                            )
                        }
                        FilterChip(
                            selected = ringtoneUri.isNullOrBlank(),
                            onClick = {
                                stopSoundPreview()
                                ringtoneUri = null
                                ringtoneName = ""
                            },
                            label = { Text("Padrão do sistema") }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            stopSoundPreview()
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (!ringtoneUri.isNullOrBlank() && !AlarmSoundCatalog.isBuiltIn(ringtoneUri)) {
                                "Trocar MP3 do celular"
                            } else {
                                "Escolher MP3 do celular"
                            }
                        )
                    }
                }
            }

            // Anti-Cheat & Audio Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Volume e Proteção Anti-Trapaça",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    SettingToggleRow(
                        title = "Travar volume do alarme",
                        subtitle = "Impede abaixar ou silenciar o alarme enquanto toca",
                        checked = lockVolume,
                        onCheckedChange = { lockVolume = it }
                    )

                    SettingToggleRow(
                        title = "Bloquear botão Voltar e reabrir tela",
                        subtitle = "Mantém a tela do alarme ativa até concluir todas as tarefas",
                        checked = blockBackAndRelaunch,
                        onCheckedChange = { blockBackAndRelaunch = it }
                    )

                    SettingToggleRow(
                        title = "Vibração contínua",
                        subtitle = "Vibra junto com o toque do alarme",
                        checked = vibrate,
                        onCheckedChange = { vibrate = it }
                    )

                    SettingToggleRow(
                        title = "Piscar tela (Preto e Branco)",
                        subtitle = "Pisca o fundo de forma intermitente após um tempo para forçar o despertar",
                        checked = strobeFlashEnabled,
                        onCheckedChange = { strobeFlashEnabled = it }
                    )

                    if (strobeFlashEnabled) {
                        Column {
                            Text(
                                text = if (strobeFlashDelaySeconds == 0) {
                                    "Começar a piscar: Imediatamente"
                                } else {
                                    "Começar a piscar após: ${strobeFlashDelaySeconds}s"
                                }
                            )
                            Slider(
                                value = strobeFlashDelaySeconds.toFloat(),
                                onValueChange = { strobeFlashDelaySeconds = (it / 5f).roundToInt() * 5 },
                                valueRange = 0f..120f
                            )
                        }
                    }

                    Column {
                        Text(
                            text = if (gradualVolumeSeconds == 0) {
                                "Volume crescente: Desativado (começa no máximo)"
                            } else {
                                "Volume crescente: ${gradualVolumeSeconds}s"
                            }
                        )
                        Slider(
                            value = gradualVolumeSeconds.toFloat(),
                            onValueChange = { gradualVolumeSeconds = (it / 5f).roundToInt() * 5 },
                            valueRange = 0f..120f
                        )
                    }

                    Column {
                        Text("Volume máximo do alarme: ${maxVolumePercent}%")
                        Slider(
                            value = maxVolumePercent.toFloat(),
                            onValueChange = { maxVolumePercent = it.roundToInt() },
                            valueRange = 50f..100f
                        )
                    }

                    SettingToggleRow(
                        title = "Verificação de despertar (Wake-up Check)",
                        subtitle = "Pergunta se você ainda está acordado após desligar",
                        checked = wakeUpCheckEnabled,
                        onCheckedChange = { wakeUpCheckEnabled = it }
                    )

                    if (wakeUpCheckEnabled) {
                        Column {
                            Text("Verificar após: $wakeUpCheckDelayMinutes min")
                            Slider(
                                value = wakeUpCheckDelayMinutes.toFloat(),
                                onValueChange = { wakeUpCheckDelayMinutes = it.roundToInt() },
                                valueRange = 1f..30f
                            )
                            Text("Tempo para confirmar: ${wakeUpCheckTimeoutSeconds}s")
                            Slider(
                                value = wakeUpCheckTimeoutSeconds.toFloat(),
                                onValueChange = { wakeUpCheckTimeoutSeconds = (it / 10f).roundToInt() * 10 },
                                valueRange = 20f..120f
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        stopSoundPreview()
                        onTestNow(buildAlarm())
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Testar Agora")
                }
                Button(
                    onClick = { onSave(buildAlarm()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Salvar Alarme", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showBarcodeRegisterDialog) {
        AlertDialog(
            onDismissRequest = { showBarcodeRegisterDialog = false },
            title = { Text("Cadastrar Código de Barras / QR") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Aponte a câmera para o código de barras ou QR Code que você quer exigir ao acordar.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BarcodeScannerBox(
                        onBarcodeDetected = { code ->
                            missions = missions.map {
                                if (it.type == MissionType.BARCODE) it.copy(barcodeValue = code) else it
                            }
                            showBarcodeRegisterDialog = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBarcodeRegisterDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun queryFileName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index) else null
            } else {
                null
            }
        }
    }.getOrNull()
}

@Composable
private fun TimeWheelUnit(
    label: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        IconButton(onClick = onIncrement) {
            Icon(Icons.Default.Add, contentDescription = "Aumentar $label")
        }
        Text(
            text = "%02d".format(value),
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold
        )
        IconButton(onClick = onDecrement) {
            Icon(Icons.Default.Remove, contentDescription = "Diminuir $label")
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
