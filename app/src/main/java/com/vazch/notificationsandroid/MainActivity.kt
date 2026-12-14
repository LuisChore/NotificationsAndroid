package com.vazch.notificationsandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.vazch.notificationsandroid.ui.theme.NotificationsAndroidTheme


/** Notifications:
 * Notifications are reminder messages that Android Operating System shows to the user, these
 * message come from Android Apps as well as from the system itself.
 *
 * Notification Anatomy:
 *
 * 1. Small Icon: It is the icon that will be shown in the status bar and in the notification.
 * 2. App Name: It is the name of the app that is sending the notification, it will be shown in the notification.
 * 3. Timestamp: It is the time when the notification was sent.
 * 4. Large Icon: It is the icon that will be shown in the notification, it can be a picture or a logo.
 * 5. Title: It is the title of the notification, it will be shown in the notification.
 * 6. Content Text: It is the text of the notification.
 *
 *
 * Changes for API 26:
 * Starting from Android 8.0 (API level 26), all notifications must be assigned to a notification channel,
 * and the user can change the behavior of each channel, for example, the user can disable the sound of a channel,
 * or disable the vibration of a channel, or disable the notifications of a channel, etc.
 * We can have multiple channels for a single app, and each channel can have its own behavior and
 * its own level of importance, for example, we can have a channel for messages, and another channel
 * for promotions, and the user can disable the notifications of the promotions channel, but keep
 * the notifications of the messages channel.
 *
 * Changes for API 33:
 * Starting from Android 13 (API level 33), apps must request the POST_NOTIFICATIONS permission
 * in order to send notifications to the user. This permission is considered a runtime permission,
 * which means that the user can grant or deny it at any time.
 **/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotificationsAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExactPeriodicNotificationScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

