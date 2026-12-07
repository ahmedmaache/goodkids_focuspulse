package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.TimerMode
import com.example.data.model.TimerStatus

object NotificationHelper {
  const val TIMER_CHANNEL_ID = "focus_timer_ongoing"
  const val ALERTS_CHANNEL_ID = "focus_session_alerts"
  const val ONGOING_NOTIFICATION_ID = 1001
  const val COMPLETION_NOTIFICATION_ID = 1002

  fun createChannels(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val ongoingChannel = NotificationChannel(
      TIMER_CHANNEL_ID,
      context.getString(R.string.notification_channel_timer_name),
      NotificationManager.IMPORTANCE_LOW
    ).apply {
      description = context.getString(R.string.notification_channel_timer_desc)
      setShowBadge(false)
      enableVibration(false)
      setSound(null, null)
    }

    val alertChannel = NotificationChannel(
      ALERTS_CHANNEL_ID,
      context.getString(R.string.notification_channel_alerts_name),
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = context.getString(R.string.notification_channel_alerts_desc)
      enableVibration(true)
    }

    manager.createNotificationChannel(ongoingChannel)
    manager.createNotificationChannel(alertChannel)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun buildOngoingNotification(
    context: Context,
    state: TimerEngineState
  ): Notification {
    val openAppIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentPendingIntent = PendingIntent.getActivity(
      context,
      0,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val formattedTime = formatTime(state.remainingSeconds)
    val taskSuffix = state.activeTaskTitle?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
    val statusLabel = if (state.status == TimerStatus.PAUSED) "Paused" else state.mode.displayName
    val title = "$formattedTime — $statusLabel"
    val contentText = when (state.mode) {
      TimerMode.FOCUS -> "Stay focused$taskSuffix"
      TimerMode.SHORT_BREAK -> "Recharge with a short break"
      TimerMode.LONG_BREAK -> "Take a restorative long break"
    }

    val toggleActionIntent = Intent(context, FocusTimerService::class.java).apply {
      action = if (state.status == TimerStatus.RUNNING) {
        FocusTimerService.ACTION_PAUSE
      } else {
        FocusTimerService.ACTION_RESUME
      }
    }
    val togglePendingIntent = PendingIntent.getService(
      context,
      1,
      toggleActionIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val stopActionIntent = Intent(context, FocusTimerService::class.java).apply {
      action = FocusTimerService.ACTION_STOP
    }
    val stopPendingIntent = PendingIntent.getService(
      context,
      2,
      stopActionIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val elapsed = (state.totalSeconds - state.remainingSeconds).coerceAtLeast(0)
    val toggleLabel = if (state.status == TimerStatus.RUNNING) {
      context.getString(R.string.action_pause)
    } else {
      context.getString(R.string.action_resume)
    }

    return NotificationCompat.Builder(context, TIMER_CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_timer_notification)
      .setContentTitle(title)
      .setContentText(contentText)
      .setContentIntent(contentPendingIntent)
      .setOngoing(state.status == TimerStatus.RUNNING)
      .setOnlyAlertOnce(true)
      .setSilent(true)
      .setCategory(NotificationCompat.CATEGORY_PROGRESS)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setProgress(state.totalSeconds.coerceAtLeast(1), elapsed, false)
      .addAction(0, toggleLabel, togglePendingIntent)
      .addAction(0, context.getString(R.string.action_stop), stopPendingIntent)
      .build()
  }

  fun showCompletionAlert(
    context: Context,
    completedMode: TimerMode,
    nextMode: TimerMode,
    taskTitle: String?
  ) {
    if (!hasNotificationPermission(context)) return

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentPendingIntent = PendingIntent.getActivity(
      context,
      10,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val title = when (completedMode) {
      TimerMode.FOCUS -> "Focus session complete!"
      TimerMode.SHORT_BREAK -> "Short break finished"
      TimerMode.LONG_BREAK -> "Long break finished"
    }
    val body = when (completedMode) {
      TimerMode.FOCUS -> {
        val taskPart = taskTitle?.takeIf { it.isNotBlank() }?.let { " on \"$it\"" } ?: ""
        "Great work$taskPart. Ready for ${nextMode.displayName}?"
      }
      else -> "Break complete. Ready to start ${nextMode.displayName}?"
    }

    val notification = NotificationCompat.Builder(context, ALERTS_CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_timer_notification)
      .setContentTitle(title)
      .setContentText(body)
      .setContentIntent(contentPendingIntent)
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(COMPLETION_NOTIFICATION_ID, notification)
    } catch (_: SecurityException) {
      // Gracefully ignored if permission was revoked concurrently
    }
  }

  fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
  }
}
