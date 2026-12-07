package com.example.data.repository

import com.example.data.local.FocusSessionDao
import com.example.data.local.FocusSessionEntity
import com.example.data.local.FocusTaskDao
import com.example.data.local.FocusTaskEntity
import com.example.data.model.AnalyticsSummary
import com.example.data.model.CategoryBreakdown
import com.example.data.model.DailyFocusPoint
import com.example.data.model.TaskCategory
import com.example.data.model.TimerMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class FocusRepository(
  private val taskDao: FocusTaskDao,
  private val sessionDao: FocusSessionDao
) {
  val tasksFlow: Flow<List<FocusTaskEntity>> = taskDao.observeAllTasks()

  val sessionsFlow: Flow<List<FocusSessionEntity>> = sessionDao.observeAllSessions()

  val analyticsFlow: Flow<AnalyticsSummary> =
    sessionsFlow.map { sessions -> computeAnalytics(sessions) }

  suspend fun addTask(title: String, category: TaskCategory, estimatedPomodoros: Int): Long {
    val trimmed = title.trim()
    if (trimmed.isEmpty()) return -1L
    return taskDao.insertTask(
      FocusTaskEntity(
        title = trimmed,
        category = category.name,
        estimatedPomodoros = estimatedPomodoros.coerceIn(1, 12)
      )
    )
  }

  suspend fun toggleTaskCompleted(task: FocusTaskEntity) {
    taskDao.setTaskCompleted(task.id, !task.isCompleted)
  }

  suspend fun deleteTask(taskId: Long) {
    taskDao.deleteTaskById(taskId)
  }

  suspend fun clearCompletedTasks() {
    taskDao.clearCompletedTasks()
  }

  suspend fun recordCompletedSession(
    mode: TimerMode,
    durationMinutes: Int,
    taskId: Long?,
    taskTitle: String?,
    category: TaskCategory?
  ) {
    val now = System.currentTimeMillis()
    val todayKey = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    sessionDao.insertSession(
      FocusSessionEntity(
        mode = mode.name,
        durationMinutes = durationMinutes.coerceAtLeast(1),
        taskId = taskId,
        taskTitle = taskTitle,
        category = category?.name,
        completedAtMillis = now,
        dayKey = todayKey
      )
    )
    if (mode == TimerMode.FOCUS && taskId != null) {
      taskDao.incrementCompletedPomodoro(taskId)
    }
  }

  suspend fun clearAllSessionHistory() {
    sessionDao.deleteAllSessions()
  }

  private fun computeAnalytics(allSessions: List<FocusSessionEntity>): AnalyticsSummary {
    val focusSessions = allSessions.filter { it.mode == TimerMode.FOCUS.name }
    val today = LocalDate.now()
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    val todayKey = today.format(formatter)

    val sessionsByDay = focusSessions.groupBy { session ->
      if (session.dayKey.isNotBlank()) {
        session.dayKey
      } else {
        Instant.ofEpochMilli(session.completedAtMillis)
          .atZone(ZoneId.systemDefault())
          .toLocalDate()
          .format(formatter)
      }
    }

    val todayList = sessionsByDay[todayKey].orEmpty()
    val todayMinutes = todayList.sumOf { it.durationMinutes }
    val todaySessions = todayList.size

    val totalFocusMinutes = focusSessions.sumOf { it.durationMinutes }
    val totalCompletedSessions = focusSessions.size

    // Calculate current daily streak (gracefully retains streak if today isn't logged yet but yesterday was)
    var streak = 0
    var cursor = if (sessionsByDay.containsKey(todayKey)) today else today.minusDays(1)
    while (sessionsByDay.containsKey(cursor.format(formatter))) {
      streak++
      cursor = cursor.minusDays(1)
    }

    val locale = Locale.getDefault()
    val weeklyPoints = (6L downTo 0L).map { daysAgo ->
      val date = today.minusDays(daysAgo)
      val key = date.format(formatter)
      val daySessions = sessionsByDay[key].orEmpty()
      DailyFocusPoint(
        dayKey = key,
        shortLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).take(3),
        focusMinutes = daySessions.sumOf { it.durationMinutes },
        sessionCount = daySessions.size,
        isToday = daysAgo == 0L
      )
    }

    val weeklyMinutes = weeklyPoints.sumOf { it.focusMinutes }

    val categoryBreakdown =
      focusSessions
        .groupBy { TaskCategory.fromName(it.category) }
        .map { (cat, list) ->
          CategoryBreakdown(
            category = cat,
            minutes = list.sumOf { it.durationMinutes },
            sessions = list.size
          )
        }
        .sortedByDescending { it.minutes }

    return AnalyticsSummary(
      todayMinutes = todayMinutes,
      todaySessions = todaySessions,
      totalFocusMinutes = totalFocusMinutes,
      totalCompletedSessions = totalCompletedSessions,
      currentStreakDays = streak,
      weeklyMinutes = weeklyMinutes,
      weeklyPoints = weeklyPoints,
      categoryBreakdown = categoryBreakdown
    )
  }
}
