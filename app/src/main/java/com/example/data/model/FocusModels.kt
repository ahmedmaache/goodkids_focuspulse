package com.example.data.model

enum class TimerMode(val displayName: String) {
  FOCUS("Deep Focus"),
  SHORT_BREAK("Short Break"),
  LONG_BREAK("Long Break")
}

enum class TimerStatus {
  IDLE,
  RUNNING,
  PAUSED
}

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark")
}

enum class TaskCategory(val label: String) {
  CODING("Coding"),
  STUDY("Study"),
  READING("Reading"),
  WRITING("Writing"),
  DESIGN("Design"),
  GENERAL("General");

  companion object {
    fun fromName(name: String?): TaskCategory {
      return entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) }
        ?: GENERAL
    }
  }
}

data class TimerPreferences(
  val focusMinutes: Int = 25,
  val shortBreakMinutes: Int = 5,
  val longBreakMinutes: Int = 15,
  val sessionsBeforeLongBreak: Int = 4,
  val soundEnabled: Boolean = true,
  val vibrationEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val notificationPromptDismissed: Boolean = false
)

data class DailyFocusPoint(
  val dayKey: String,
  val shortLabel: String,
  val focusMinutes: Int,
  val sessionCount: Int,
  val isToday: Boolean
)

data class CategoryBreakdown(
  val category: TaskCategory,
  val minutes: Int,
  val sessions: Int
)

data class AnalyticsSummary(
  val todayMinutes: Int = 0,
  val todaySessions: Int = 0,
  val totalFocusMinutes: Int = 0,
  val totalCompletedSessions: Int = 0,
  val currentStreakDays: Int = 0,
  val weeklyMinutes: Int = 0,
  val weeklyPoints: List<DailyFocusPoint> = emptyList(),
  val categoryBreakdown: List<CategoryBreakdown> = emptyList()
)
