# Notifications Android

A small practice app I built to learn how **notifications** work on Android — those little messages that pop up at the top of your phone.

## What the app does

The app has three small demo screens, each one showing a different way to send a notification:

| Screen | What happens |
|---|---|
| **Local notification** | Tap a counter button. Every 5th tap, the app sends you a notification right away. |
| **Daily notification** | Pick a time, and the app reminds you around that time every day. |
| **Exact-time notification** | Pick a time, and the app reminds you at exactly that minute. |

## Topics

### What a notification is made of
Every notification has a few parts: a **small icon**, the **app name**, the **time** it arrived, a **title**, and the **message text**. Some can also show a larger picture.

###  Channels: grouping notifications by type
Since Android 8, every notification must belong to a **channel**, like a category. Think of an app with "Messages" and "Promotions" channels: you can mute promotions and still get your messages. The app creates its channel before it sends anything.

###  Asking for permission
Since Android 13, apps have to **ask you first** before they can send notifications. You see a pop-up asking "Allow notifications?" If you say no, the app respects that.

###  A special permission for exact alarms
Showing a notification at an **exact** minute uses extra battery, so Android treats it as a special permission. There's no pop-up for it. Instead, the app opens the phone's **Settings** screen so you can turn on "Alarms & reminders" yourself.

###  Scheduling things for later
The app uses Android's built-in **alarm service** to say "wake me up at this time." It works even when the app is closed.

###  A listener that waits for the alarm
When the alarm goes off, a small "listener" inside the app hears it and shows the notification. The app doesn't need to be open for this to work.

###  A pass for "do this later"
To schedule something for later, the app hands Android a kind of **pre-approved pass**. The pass says: "when the time comes, run this part of my app."

###  Exact time vs. battery life
Android offers different kinds of alarms:
- **Approximate**: may arrive a few minutes late, but saves battery. Good for daily reminders.
- **Exact**: arrives on the dot, but costs more battery. Good for things like alarm clocks or medicine reminders.

###  Picking a time
The app shows a friendly **clock picker** in a pop-up, so you can choose the hour and minute for your reminder.

## Built with

- **Kotlin**: the programming language
- **Jetpack Compose**: the modern way to build Android screens
- **Material 3**: Google's design style for buttons, dialogs and the time picker

## How to run it

1. Open the project in **Android Studio**.
2. Wait for it to finish setting up (syncing).
3. Press **Run** with a phone or emulator connected.

> 💡 To try a different demo screen, open `MainActivity.kt` and swap `ExactPeriodicNotificationScreen` for `LocalNotificationScreen` or `PeriodicNotificationScreen`.
