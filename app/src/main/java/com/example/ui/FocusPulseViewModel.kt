package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.FocusPulseApp
import com.example.data.local.FocusTaskEntity
import com.example.data.model.AnalyticsSummary
import com.example.data.model.TaskCategory
import com.example.data.model.ThemeMode
import com.example.data.model.TimerMode
import com.example.data.model.TimerPreferences
import com.example.service.FocusTimerService
import com.example.service.TimerEngineState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FocusPulseViewModel(application: Application) : AndroidViewModel(application) {

  private val app = application as FocusPulseApp
  private val focusRepo = app.focusRepository
  private val prefsRepo = app.preferencesRepository
  private val timerHolder = app.timerStateHolder

  val timerState: StateFlow<TimerEngineState> = timerHolder.state

  val preferences: StateFlow<TimerPreferences> = prefsRepo.preferencesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = TimerPreferences()
  )

  val tasks: StateFlow<List<FocusTaskEntity>> = focusRepo.tasksFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = emptyList()
  )

  val analytics: StateFlow<AnalyticsSummary> = focusRepo.analyticsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = AnalyticsSummary()
  )

  fun selectMode(mode: TimerMode) {
    timerHolder.selectMode(mode)
  }

  fun startOrResumeTimer(context: Context) {
    FocusTimerService.sendCommand(context, FocusTimerService.ACTION_START)
  }

  fun pauseTimer(context: Context) {
    FocusTimerService.sendCommand(context, FocusTimerService.ACTION_PAUSE)
  }

  fun resetTimer(context: Context) {
    FocusTimerService.sendCommand(context, FocusTimerService.ACTION_STOP)
  }

  fun skipSession(context: Context) {
    FocusTimerService.sendCommand(context, FocusTimerService.ACTION_SKIP)
  }

  fun clearCompletedBanner() {
    timerHolder.clearCompletedBanner()
  }

  fun attachTask(task: FocusTaskEntity?) {
    if (task == null) {
      timerHolder.attachTask(null, null, null)
    } else {
      timerHolder.attachTask(
        taskId = task.id,
        title = task.title,
        category = TaskCategory.fromName(task.category)
      )
    }
  }

  fun addTask(title: String, category: TaskCategory, estimatedPomodoros: Int) {
    viewModelScope.launch {
      val newId = focusRepo.addTask(title, category, estimatedPomodoros)
      if (newId > 0L && timerState.value.activeTaskId == null) {
        timerHolder.attachTask(newId, title.trim(), category)
      }
    }
  }

  fun toggleTaskCompleted(task: FocusTaskEntity) {
    viewModelScope.launch {
      focusRepo.toggleTaskCompleted(task)
      if (!task.isCompleted && timerState.value.activeTaskId == task.id) {
        timerHolder.attachTask(null, null, null)
      }
    }
  }

  fun deleteTask(taskId: Long) {
    viewModelScope.launch {
      if (timerState.value.activeTaskId == taskId) {
        timerHolder.attachTask(null, null, null)
      }
      focusRepo.deleteTask(taskId)
    }
  }

  fun clearCompletedTasks() {
    viewModelScope.launch {
      focusRepo.clearCompletedTasks()
    }
  }

  fun updateFocusMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateFocusMinutes(minutes) }
  }

  fun updateShortBreakMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateShortBreakMinutes(minutes) }
  }

  fun updateLongBreakMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateLongBreakMinutes(minutes) }
  }

  fun updateSessionsBeforeLongBreak(count: Int) {
    viewModelScope.launch { prefsRepo.updateSessionsBeforeLongBreak(count) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setVibrationEnabled(enabled) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun dismissNotificationPrompt() {
    viewModelScope.launch { prefsRepo.setNotificationPromptDismissed(true) }
  }

  fun clearAllSessionHistory() {
    viewModelScope.launch { focusRepo.clearAllSessionHistory() }
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(FocusPulseViewModel::class.java)) {
        return FocusPulseViewModel(application) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
