package com.vazch.notificationsandroid

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontVariation
import androidx.core.content.ContextCompat
import java.util.Calendar

/** Periodic Notification:
 * Periodic notifications are notifications that are sent from the app itself,
 * they are sent at a specific time interval, for example, every 15 minutes, every hour, every day, etc.
 *
 * In order to  send periodic notifications, we are going to use a BroadcastReceiver, which is a
 * component that allows us to receive and respond to broadcast messages from the system or other apps.
 *
 * AlarmManager:
 * It is a system service that allows us to schedule and manage periodic notifications. We can use
 * it to schedule notifications at a specific time interval, for example, every 15 minutes, every hour,
 * every day, etc.
 *
 *
 * BroadcastReceiver:
 * It is a component that listens for broadcast messages from the system or other apps, and it
 * allows us to respond to those messages by executing some code, for example, we can show a notification
 * when the user receives a new message
 *
 * Steps:
 * 1. Create a BroadcastReceiver class that will receive the broadcast message and show the notification.
 * 2. Register the BroadcastReceiver in the AndroidManifest.xml file.
 * 3. Create a notification channel.
 * 4. Create a notification in the BroadcastReceiver class.
 * 5. Schedule the periodic notification using AlarmManager.
 *
 * Parameters of AlarmManager.setInexactRepeating() method:
 * 1. type: The type of alarm, for example, RTC_WAKEUP, ELAPSED_REALTIME_WAKEUP, etc.
 * 2. triggerAtMillis: The time at which the alarm should first go off, in milliseconds.
 * 3. intervalMillis: The interval between subsequent repeats of the alarm, in milliseconds.
 * 4. operation: A PendingIntent to be fired when the alarm goes off.
 *
 * RTC_WAKEUP: It is a type of alarm that wakes up the device when the alarm goes off, and
 * it uses the real-time clock (RTC) to trigger the alarm.
 *
 * RTC: It is a type of alarm that does not wake up the device when the alarm goes off, and
 * it uses the real-time clock (RTC) to trigger the alarm.
 *
 * ELAPSED_REALTIME_WAKEUP: It is a type of alarm that wakes up the device when the alarm goes off, and
 * it uses the elapsed real-time clock to trigger the alarm.
 *
 */

/** AlarmManager methods comparison
 *  Android's AlarmManager provides several methods to schedule tasks based on how exact the timing
 *  needs to be and whether the task repeats, balancing user experience against battery life
 *
 *  setExact()
 *  Time Precision: Exact
 *  Repeats: No
 *  Wakes Device - Doze Mode: No
 *  Use Case: Exact timers or reminders while screen is on
 *
 *  setExactAndAllowWhileIdle()
 *  Time Precision: Exact
 *  Repeats: No
 *  Wakes Device - Doze Mode: Yes
 *  Use Case: Exact timers or reminders while device is idle
 *
 *  setInexactRepeating()
 *  Time Precision: Approximate
 *  Repeats: Yes
 *  Wakes Device - Doze Mode: No
 *  Use Case: Periodic timers or reminders with acceptable delay (Use WorkManager)
 *
 *  setAlarmClock()
 *  Time Precision: Exact
 *  Repeats: No
 *  Wakes Device - Doze Mode: Yes
 *  Use Case: User-visible alarm clocks, timers, and critical medical reminders.
 *
 */


/** SCHEDULE_EXACT_ALARM Permission:
 * This permission is considered as a Special Permission so, it is not enough to define it
 * in the Manifest File, but it won't be treated as a Runtime Permission, this is not considered
 * dangerous, but it affects the system behavior. It should be managed by user preference,
 * not by the app.
 *
 * Since this is not handled as a Runtime Permission (via a dialog), we need to send the user to
 * the settings so they can grant it.
 *
 * alarmManager.canScheduleExactAlarms() method can be used to check if the user has granted
 * this permission.
 *
 * Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM) can be used to send the
 * user to the settings so they can grant it.
 *
 *
 */

@SuppressLint("NewApi")
@Composable
fun ExactPeriodicNotificationScreen(
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current
){

    var showTimePickerDialog by remember { mutableStateOf(false) }

    // Notification Permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // startNotification(context)
            hasExactAlarmPermission(
                context = context,
                onExactAlarmGranted = {
                    showTimePickerDialog = true
                }
            )

        } else {
            // Permission denied, show a message to the user
        }

    }

    LaunchedEffect(Unit){
        createNotificationChannel(context)
    }
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center,
    ){
        Button(
            onClick = {
                hasNotificationPermission(context, permissionLauncher){
                    // Permission granted, start the periodic notification flow
                    hasExactAlarmPermission(
                        context = context,
                        onExactAlarmGranted = {
                            showTimePickerDialog = true
                        }
                    )
                }
            }
        ){
            Text("Set Periodic Notification")
        }
    }
    if (showTimePickerDialog) {
        CustomTimePickerDialog(
            context = context,
            onDismiss = { showTimePickerDialog = false }
        )
    }
}

private fun hasNotificationPermission(
    context: Context,
    activityResultLauncher: ActivityResultLauncher<String>,
    onGranted: () -> Unit,
){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        if(ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED){
            onGranted()
        }else{
            // request permission using ActivityResultLauncher.launch() method.
            activityResultLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }else{
        onGranted()
    }
}


private fun createNotificationChannel(context: Context){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
        val channelName = "Local Notification Channel"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(PERIODIC_NOTIFICATION_CHANNEL_ID, channelName, importance)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomTimePickerDialog(
    context: Context,
    onDismiss: () -> Unit,
){
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val timePickerState = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = false,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Select Time")
        },
        text = {
            TimePicker(
                state = timePickerState
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    calendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    calendar.set(Calendar.MINUTE, timePickerState.minute)
                    // Schedule the periodic notification using AlarmManager with the selected time
                    scheduleExactPeriodicNotification(context,calendar)
                    onDismiss()
                }
            ) {
                Text("Set")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )


}

@RequiresApi(Build.VERSION_CODES.S)
fun hasExactAlarmPermission(
    context: Context,
    onExactAlarmGranted: () -> Unit
){
    val hasPermission = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }
    if(hasPermission){
        onExactAlarmGranted()
    }else{
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        context.startActivity(intent)
    }
}

fun scheduleExactPeriodicNotification(context: Context, calendar: Calendar) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, NotificationReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        FLAG_IMMUTABLE
    )

    alarmManager.setExact(
        AlarmManager.RTC_WAKEUP,
        calendar.timeInMillis,
        pendingIntent
    )
}















