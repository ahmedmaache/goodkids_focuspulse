package com.example.service

import com.example.data.model.TaskCategory
import com.example.data.model.TimerMode
import com.example.data.model.TimerPreferences
import com.example.data.model.TimerStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TimerEngineState(
  val mode: TimerMode = TimerMode.FOCUS,
  val status: TimerStatus = TimerStatus.IDLE,
  val totalSeconds: Int = 25 * 60,
  val remainingSeconds: Int = 25 * 60,
  val activeTaskId: Long? = null,
  val activeTaskTitle: String? = null,
  val activeCategory: TaskCategory? = null,
  val completedFocusInCycle: Int = 0,
  val sessionsBeforeLongBreak: Int = 4,
  val lastCompletedBanner: String? = null
) {
  val progress: Float
    get() = if (totalSeconds > 0) {
      ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }
}

class TimerStateHolder {
  private val _state = MutableStateFlow(TimerEngineState())
  val state: StateFlow<TimerEngineState> = _state.asStateFlow()

  private var latestPrefs = TimerPreferences()

  fun syncPreferences(prefs: TimerPreferences) {
    latestPrefs = prefs
    _state.update { current ->
      if (current.status == TimerStatus.IDLE) {
        val secs = durationSecondsFor(current.mode, prefs)
        current.copy(
          totalSeconds = secs,
          remainingSeconds = secs,
          sessionsBeforeLongBreak = prefs.sessionsBeforeLongBreak
        )
      } else {
        current.copy(sessionsBeforeLongBreak = prefs.sessionsBeforeLongBreak)
      }
    }
  }

  fun selectMode(mode: TimerMode) {
    _state.update { current ->
      if (current.status != TimerStatus.IDLE) return@update current
      val secs = durationSecondsFor(mode, latestPrefs)
      current.copy(
        mode = mode,
        totalSeconds = secs,
        remainingSeconds = secs,
        lastCompletedBanner = null
      )
    }
  }

  fun attachTask(taskId: Long?, title: String?, category: TaskCategory?) {
    _state.update { current ->
      current.copy(
        activeTaskId = taskId,
        activeTaskTitle = title,
        activeCategory = category
      )
    }
  }

  fun clearCompletedBanner() {
    _state.update { it.copy(lastCompletedBanner = null) }
  }

  internal fun markRunning() {
    _state.update { it.copy(status = TimerStatus.RUNNING, lastCompletedBanner = null) }
  }

  internal fun markPaused() {
    _state.update { it.copy(status = TimerStatus.PAUSED) }
  }

  internal fun updateRemainingSeconds(remaining: Int) {
    _state.update { it.copy(remainingSeconds = remaining.coerceAtLeast(0)) }
  }

  internal fun resetToIdle(mode: TimerMode = _state.value.mode, banner: String? = null) {
    val secs = durationSecondsFor(mode, latestPrefs)
    _state.update { current ->
      current.copy(
        mode = mode,
        status = TimerStatus.IDLE,
        totalSeconds = secs,
        remainingSeconds = secs,
        lastCompletedBanner = banner
      )
    }
  }

  internal fun onSessionCompleted(): TimerMode {
    val current = _state.value
    val nextCycleCount: Int
    val nextMode: TimerMode
    if (current.mode == TimerMode.FOCUS) {
      val incremented = current.completedFocusInCycle + 1
      if (incremented >= latestPrefs.sessionsBeforeLongBreak) {
        nextCycleCount = 0
        nextMode = TimerMode.LONG_BREAK
      } else {
        nextCycleCount = incremented
        nextMode = TimerMode.SHORT_BREAK
      }
    } else {
      nextCycleCount = current.completedFocusInCycle
      nextMode = TimerMode.FOCUS
    }

    val nextSeconds = durationSecondsFor(nextMode, latestPrefs)
    val banner = when (current.mode) {
      TimerMode.FOCUS -> "Focus session complete! Time for ${nextMode.displayName}."
      TimerMode.SHORT_BREAK -> "Break complete! Ready for Deep Focus."
      TimerMode.LONG_BREAK -> "Long break complete! Ready for a fresh cycle."
    }

    _state.update {
      it.copy(
        mode = nextMode,
        status = TimerStatus.IDLE,
        totalSeconds = nextSeconds,
        remainingSeconds = nextSeconds,
        completedFocusInCycle = nextCycleCount,
        lastCompletedBanner = banner
      )
    }
    return nextMode
  }

  fun durationMinutesFor(mode: TimerMode, prefs: TimerPreferences = latestPrefs): Int {
    return when (mode) {
      TimerMode.FOCUS -> prefs.focusMinutes
      TimerMode.SHORT_BREAK -> prefs.shortBreakMinutes
      TimerMode.LONG_BREAK -> prefs.longBreakMinutes
    }
  }

  private fun durationSecondsFor(mode: TimerMode, prefs: TimerPreferences): Int {
    return durationMinutesFor(mode, prefs) * 60
  }
}
