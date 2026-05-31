package com.example.lab11

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.lab11.ui.theme.Lab11Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Lab11Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BreakReminderScreen()
                }
            }
        }
    }
}

@Composable
fun BreakReminderScreen() {
    val context = LocalContext.current

    var notificationPermissionGranted by remember {
        mutableStateOf(checkNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            notificationPermissionGranted = isGranted

            if (isGranted) {
                Toast.makeText(
                    context,
                    "Разрешение на уведомления получено",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    "Разрешение на уведомления не выдано",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Умные напоминания о перерывах",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermissionGranted) {
            Button(
                onClick = {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            ) {
                Text("Разрешить уведомления")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    notificationPermissionGranted = true

                    val alarmManager =
                        context.getSystemService(android.app.AlarmManager::class.java)

                    if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !alarmManager.canScheduleExactAlarms()
                    ) {
                        Toast.makeText(
                            context,
                            "Нужно разрешение на точные будильники в настройках",
                            Toast.LENGTH_LONG
                        ).show()

                        val intent = Intent(
                            android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                        )
                        context.startActivity(intent)
                    } else {
                        val helper = NotificationHelper(context)
                        helper.scheduleReminder(50)

                        Toast.makeText(
                            context,
                            "Напоминание установлено через 50 минут",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Начать работу (50 мин)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    notificationPermissionGranted = true

                    val helper = NotificationHelper(context)
                    helper.showBreakReminder()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Тест уведомления (сейчас)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    val helper = NotificationHelper(context)
                    helper.showProgressNotification()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Загрузить файл")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    notificationPermissionGranted = true

                    val helper = NotificationHelper(context)
                    helper.showGroupedNotifications()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Показать группу уведомлений")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    notificationPermissionGranted = true

                    val helper = NotificationHelper(context)
                    helper.showCustomNotification()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Кастомное уведомление")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (checkNotificationPermission(context)) {
                    notificationPermissionGranted = true

                    val helper = NotificationHelper(context)
                    helper.showMessagingNotificationWithImage()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            enabled = notificationPermissionGranted ||
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            Text("Чат с изображением")
        }

    }
}


fun checkNotificationPermission(context: android.content.Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Lab11Theme {
        BreakReminderScreen()
    }
}