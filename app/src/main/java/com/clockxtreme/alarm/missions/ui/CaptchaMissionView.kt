package com.clockxtreme.alarm.missions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clockxtreme.alarm.data.MissionConfig
import com.clockxtreme.alarm.data.MissionDifficulty
import com.clockxtreme.alarm.missions.MissionGenerators

@Composable
fun CaptchaMissionView(
    config: MissionConfig,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalRounds = config.count.coerceAtLeast(1)
    var completedRounds by remember(config) { mutableIntStateOf(0) }
    var expectedCode by remember(config, completedRounds) {
        mutableStateOf(MissionGenerators.generateCaptcha(config.difficulty))
    }
    var typedText by remember(config, completedRounds) { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun verify() {
        if (MissionGenerators.validateCaptcha(expectedCode, typedText, config.difficulty)) {
            errorMessage = null
            val next = completedRounds + 1
            if (next >= totalRounds) {
                onCompleted()
            } else {
                completedRounds = next
            }
        } else {
            errorMessage = "Texto não confere! Digite exatamente como exibido."
            typedText = ""
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Código ${completedRounds + 1} de $totalRounds",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (config.difficulty == MissionDifficulty.HARD) {
                "Diferencia maiúsculas e minúsculas"
            } else {
                "Digite o código abaixo"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = expectedCode.toCharArray().joinToString(" "),
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = 22.dp, horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = typedText,
            onValueChange = {
                typedText = it
                errorMessage = null
            },
            label = { Text("Digite o código") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { verify() }),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { verify() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Confirmar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
