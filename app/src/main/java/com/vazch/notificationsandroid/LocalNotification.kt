package com.vazch.notificationsandroid

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** LocalNotification:
 * Local notifications are notifications that are sent from the app itself, they are not sent from
 * a server or any other external source. They are used to notify the user about something that
 * happened in the app, for example, a new message, a new event, etc.
 *
 *
 * Steps to create a local notification:
 * 1. Defines POST_NOTIFICATIONS permission in the Manifest file
 * 2. Define the ActivityResultLauncher to request the permission at runtime
 * 3. Create a NotificationChannel inside LaunchEffect to create the channel when the app is launched
 * 4. Check permission at runtime using ContextCompat.checkSelfPermission() method.
 * 5. If permission is not granted, request permission using ActivityResultLauncher.launch() method.
 * 6. If permission is granted, create and show the notification using NotificationCompat.Builder() class.
 */

/** Notification Channels:
 *  Notification channels are a new feature introduced in Android 8.0 (API level 26) that allows
 *  apps to group notifications into categories, and the user can change the behavior of each category,
 *  for example, the user can disable the sound of a category, or disable the vibration of a category,
 *  or disable the notifications of a category, etc.
 *
 *  Parameters of a notification channel:
 *  1. Channel ID: It is a unique string that identifies the channel, it is used to create the channel
 *  and to send notifications to the channel.
 *  2. Channel Name: It is a user-visible name that describes the channel, it is shown in the notification settings.
 *  3. Importance Level: It is an integer that defines the importance of the channel
 *
 *  NotificationManager:
 *  It is a system service that is used to manage notifications, it is used to create notification channels,
 *  All these system services are accessed using the getSystemService() and they control
 *  the behavior of the system, for example, the NotificationManager controls the behavior of notifications,
 *  the AlarmManager controls the behavior of alarms, the LocationManager controls the behavior of location
 *
 *  NotificationManagerCompat:
 *  It is a compatibility library that is used to manage notifications, it is the backup compatibility
 *  library for NotificationManager, the difference between them is that NotificationManagerCompat
 *  is used to support older versions of Android, and it provides a simpler API to create and show
 *  notifications, it also provides some additional features that are not available in NotificationManager,
 *  for example, it provides the ability to create notification channels on older versions of Android,
 *  and it provides the ability to create notification groups.
 *
 */

const val NOTIFICATION_CHANNEL_ID = "local_notification_channel_id"
const val NOTIFICATION_ID = 1
@Composable
fun LocalNotificationScreen(
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current
){
    var counter by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNotification(context)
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
                counter++
                if(counter % 5 == 0){
                    hasNotificationPermission(context, permissionLauncher)
                }
            }
        ){
            Text(counter.toString())
        }
    }
}

private fun hasNotificationPermission(
    context: Context,
    activityResultLauncher: ActivityResultLauncher<String>,
){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        if(ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED){
            // start notification
            startNotification(context)
        }else{
            // request permission using ActivityResultLauncher.launch() method.
            activityResultLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }else{
        // start notification
        startNotification(context)
    }
}


private fun createNotificationChannel(context: Context){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
        val channelName = "Local Notification Channel"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, channelName, importance)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}


@SuppressLint("MissingPermission")
private fun startNotification(context: Context){
    val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(R.drawable.small_icon_notification)
        .setContentTitle("Local Notification")
        .setContentText("This is a local notification.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)

    val notificationManagerCompat = NotificationManagerCompat.from(context)
    notificationManagerCompat.notify(NOTIFICATION_ID, builder.build())
}
















