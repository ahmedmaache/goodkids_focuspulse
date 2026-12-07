package com.example

import com.example.data.model.TimerMode
import com.example.data.model.TimerPreferences
import com.example.data.model.TimerStatus
import com.example.service.NotificationHelper
import com.example.service.TimerStateHolder
import org.junit.Assert.assertEquals
import org.junit.Test

class FocusLogicTest {

  @Test
  fun `timer state holder cycles focus to short break and long break`() {
    val holder = TimerStateHolder()
    holder.syncPreferences(
      TimerPreferences(
        focusMinutes = 25,
        shortBreakMinutes = 5,
        longBreakMinutes = 15,
        sessionsBeforeLongBreak = 2
      )
    )

    assertEquals(TimerMode.FOCUS, holder.state.value.mode)
    assertEquals(1500, holder.state.value.remainingSeconds)

    // Complete 1st focus -> Short Break
    val next1 = holder.onSessionCompleted()
    assertEquals(TimerMode.SHORT_BREAK, next1)
    assertEquals(300, holder.state.value.remainingSeconds)
    assertEquals(TimerStatus.IDLE, holder.state.value.status)

    // Complete short break -> Focus
    val next2 = holder.onSessionCompleted()
    assertEquals(TimerMode.FOCUS, next2)
    assertEquals(1500, holder.state.value.remainingSeconds)

    // Complete 2nd focus -> Long Break
    val next3 = holder.onSessionCompleted()
    assertEquals(TimerMode.LONG_BREAK, next3)
    assertEquals(900, holder.state.value.remainingSeconds)
    assertEquals(0, holder.state.value.completedFocusInCycle)
  }

  @Test
  fun `formatTime formats minutes and seconds accurately`() {
    assertEquals("25:00", NotificationHelper.formatTime(1500))
    assertEquals("00:05", NotificationHelper.formatTime(5))
    assertEquals("00:00", NotificationHelper.formatTime(-3))
  }
}
