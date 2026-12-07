package com.example.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.FocusPulseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FocusTimerService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var countdownJob: Job? = null
  private var endElapsedRealtimeMs: Long = 0L

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_START, ACTION_RESUME -> startOrResumeTimer()
      ACTION_PAUSE -> pauseTimer()
      ACTION_STOP -> stopTimer()
      ACTION_SKIP -> skipToNextMode()
    }
    return START_NOT_STICKY
  }

  private fun startOrResumeTimer() {
    val app = application as FocusPulseApp
    val stateHolder = app.timerStateHolder
    val current = stateHolder.state.value

    if (countdownJob?.isActive == true && current.status == com.example.data.model.TimerStatus.RUNNING) {
      return
    }

    val remaining = current.remainingSeconds.coerceAtLeast(1)
    endElapsedRealtimeMs = SystemClock.elapsedRealtime() + remaining * 1000L
    stateHolder.markRunning()

    promoteToForeground(stateHolder.state.value)

    countdownJob?.cancel()
    countdownJob = serviceScope.launch {
      var lastNotifiedSecond = remaining
      while (isActive) {
        val millisLeft = endElapsedRealtimeMs - SystemClock.elapsedRealtime()
        if (millisLeft <= 0L) {
          stateHolder.updateRemainingSeconds(0)
          handleSessionCompleted(app)
          break
        }
        val secondsLeft = ((millisLeft + 999L) / 1000L).toInt()
        if (secondsLeft != lastNotifiedSecond) {
          lastNotifiedSecond = secondsLeft
          stateHolder.updateRemainingSeconds(secondsLeft)
          updateOngoingNotification(stateHolder.state.value)
        }
        delay(250L)
      }
    }
  }

  private fun pauseTimer() {
    countdownJob?.cancel()
    countdownJob = null
    val app = application as FocusPulseApp
    val stateHolder = app.timerStateHolder
    val millisLeft = (endElapsedRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
    if (stateHolder.state.value.status == com.example.data.model.TimerStatus.RUNNING) {
      stateHolder.updateRemainingSeconds(((millisLeft + 999L) / 1000L).toInt())
    }
    stateHolder.markPaused()
    promoteToForeground(stateHolder.state.value)
  }

  private fun stopTimer() {
    countdownJob?.cancel()
    countdownJob = null
    val app = application as FocusPulseApp
    app.timerStateHolder.resetToIdle()
    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private fun skipToNextMode() {
    countdownJob?.cancel()
    countdownJob = null
    val app = application as FocusPulseApp
    val currentMode = app.timerStateHolder.state.value.mode
    val nextMode = if (currentMode == com.example.data.model.TimerMode.FOCUS) {
      com.example.data.model.TimerMode.SHORT_BREAK
    } else {
      com.example.data.model.TimerMode.FOCUS
    }
    app.timerStateHolder.resetToIdle(mode = nextMode)
    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private suspend fun handleSessionCompleted(app: FocusPulseApp) {
    val stateHolder = app.timerStateHolder
    val completedState = stateHolder.state.value
    val prefs = app.preferencesRepository.preferencesFlow.first()
    val durationMinutes = (completedState.totalSeconds / 60).coerceAtLeast(1)

    // Persist session locally in Room (on IO dispatcher)
    serviceScope.launch(Dispatchers.IO) {
      app.focusRepository.recordCompletedSession(
        mode = completedState.mode,
        durationMinutes = durationMinutes,
        taskId = completedState.activeTaskId,
        taskTitle = completedState.activeTaskTitle,
        category = completedState.activeCategory
      )
    }

    if (prefs.soundEnabled) {
      playCompletionTone()
    }
    if (prefs.vibrationEnabled) {
      triggerCompletionVibration()
    }

    val nextMode = stateHolder.onSessionCompleted()
    NotificationHelper.showCompletionAlert(
      context = this,
      completedMode = completedState.mode,
      nextMode = nextMode,
      taskTitle = completedState.activeTaskTitle
    )

    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private fun promoteToForeground(state: TimerEngineState) {
    val notification = NotificationHelper.buildOngoingNotification(this, state)
    val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
    } else {
      0
    }
    ServiceCompat.startForeground(
      this,
      NotificationHelper.ONGOING_NOTIFICATION_ID,
      notification,
      fgsType
    )
  }

  private fun updateOngoingNotification(state: TimerEngineState) {
    if (!NotificationHelper.hasNotificationPermission(this)) return
    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    manager.notify(
      NotificationHelper.ONGOING_NOTIFICATION_ID,
      NotificationHelper.buildOngoingNotification(this, state)
    )
  }

  private fun playCompletionTone() {
    try {
      val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
      ringtone?.play()
    } catch (_: Exception) {
      // Ignore audio focus or missing ringtone issues
    }
  }

  private fun triggerCompletionVibration() {
    try {
      val pattern = longArrayOf(0L, 180L, 120L, 260L)
      val effect = VibrationEffect.createWaveform(pattern, -1)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vm.defaultVibrator.vibrate(effect)
      } else {
        @Suppress("DEPRECATION")
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(effect)
      }
    } catch (_: Exception) {
      // Gracefully ignore on devices without vibrator hardware
    }
  }

  override fun onDestroy() {
    countdownJob?.cancel()
    serviceScope.cancel()
    super.onDestroy()
  }

  companion object {
    const val ACTION_START = "com.example.service.action.START"
    const val ACTION_PAUSE = "com.example.service.action.PAUSE"
    const val ACTION_RESUME = "com.example.service.action.RESUME"
    const val ACTION_STOP = "com.example.service.action.STOP"
    const val ACTION_SKIP = "com.example.service.action.SKIP"

    fun sendCommand(context: Context, action: String) {
      val intent = Intent(context, FocusTimerService::class.java).apply {
        this.action = action
      }
      if (action == ACTION_START || action == ACTION_RESUME) {
        ContextCompat.startForegroundService(context, intent)
      } else {
        context.startService(intent)
      }
    }
  }
}
