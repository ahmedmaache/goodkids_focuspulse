package com.example

import android.app.Application
import com.example.data.local.FocusPulseDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FocusRepository
import com.example.service.NotificationHelper
import com.example.service.TimerStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FocusPulseApp : Application() {

  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  val database: FocusPulseDatabase by lazy { FocusPulseDatabase.getInstance(this) }
  val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
  val focusRepository: FocusRepository by lazy {
    FocusRepository(
      taskDao = database.focusTaskDao(),
      sessionDao = database.focusSessionDao()
    )
  }
  val timerStateHolder: TimerStateHolder by lazy { TimerStateHolder() }

  override fun onCreate() {
    super.onCreate()
    NotificationHelper.createChannels(this)
    applicationScope.launch {
      preferencesRepository.preferencesFlow.collect { prefs ->
        timerStateHolder.syncPreferences(prefs)
      }
    }
  }
}
