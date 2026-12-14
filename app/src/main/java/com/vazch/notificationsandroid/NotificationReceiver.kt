package com.vazch.notificationsandroid

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat


const val PERIODIC_NOTIFICATION_CHANNEL_ID = "local_notification_channel_id"
const val PERIODIC_NOTIFICATION_ID = 2

class NotificationReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.let {
            startNotification(it)
        }
    }
}

@SuppressLint("MissingPermission")
private fun startNotification(context: Context){
    val builder = NotificationCompat.Builder(context, PERIODIC_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(R.drawable.small_icon_notification)
        .setContentTitle("Periodic Notification")
        .setContentText("This is a periodic notification.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)

    val notificationManagerCompat = NotificationManagerCompat.from(context)
    notificationManagerCompat.notify(PERIODIC_NOTIFICATION_ID, builder.build())
}



