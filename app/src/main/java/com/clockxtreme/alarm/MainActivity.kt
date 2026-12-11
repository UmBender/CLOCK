package com.clockxtreme.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.clockxtreme.alarm.data.AlarmEntity
import com.clockxtreme.alarm.ui.AlarmViewModel
import com.clockxtreme.alarm.ui.editor.AlarmEditorScreen
import com.clockxtreme.alarm.ui.list.AlarmListScreen
import com.clockxtreme.alarm.ui.theme.ClockXtremeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClockXtremeTheme {
                ClockXtremeNavHost()
            }
        }
    }
}

@Composable
private fun ClockXtremeNavHost(viewModel: AlarmViewModel = viewModel()) {
    val navController = rememberNavController()
    val alarms by viewModel.alarms.collectAsState()

    NavHost(navController = navController, startDestination = "alarm_list") {
        composable("alarm_list") {
            AlarmListScreen(
                alarms = alarms,
                canScheduleExactAlarms = viewModel.canScheduleExactAlarms(),
                onAddAlarm = { navController.navigate("alarm_editor/0") },
                onEditAlarm = { id -> navController.navigate("alarm_editor/$id") },
                onToggleAlarm = { alarm, enabled -> viewModel.toggleAlarm(alarm, enabled) },
                onDeleteAlarm = { alarm -> viewModel.deleteAlarm(alarm) },
                onTestAlarm = { alarm -> viewModel.testAlarmNow(alarm) }
            )
        }

        composable(
            route = "alarm_editor/{alarmId}",
            arguments = listOf(navArgument("alarmId") { type = NavType.LongType })
        ) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getLong("alarmId") ?: 0L
            var loadedAlarm by remember(alarmId) { mutableStateOf<AlarmEntity?>(null) }

            LaunchedEffect(alarmId) {
                loadedAlarm = if (alarmId == 0L) {
                    AlarmEntity()
                } else {
                    viewModel.loadAlarm(alarmId) ?: AlarmEntity()
                }
            }

            loadedAlarm?.let { initial ->
                AlarmEditorScreen(
                    initialAlarm = initial,
                    onSave = { updated ->
                        viewModel.saveAlarm(updated) {
                            navController.popBackStack()
                        }
                    },
                    onTestNow = { updated ->
                        viewModel.testAlarmNow(updated)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
