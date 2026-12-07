package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FocusTaskEntity
import com.example.data.model.TaskCategory
import com.example.data.model.TimerMode
import com.example.data.model.TimerPreferences
import com.example.data.model.TimerStatus
import com.example.service.NotificationHelper
import com.example.service.TimerEngineState
import com.example.ui.components.AddTaskBottomSheet
import com.example.ui.components.icon
import com.example.ui.theme.LocalFocusExtendedColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
  timerState: TimerEngineState,
  preferences: TimerPreferences,
  tasks: List<FocusTaskEntity>,
  onSelectMode: (TimerMode) -> Unit,
  onStartOrResume: () -> Unit,
  onPause: () -> Unit,
  onReset: () -> Unit,
  onSkip: () -> Unit,
  onAttachTask: (FocusTaskEntity?) -> Unit,
  onCreateTask: (String, TaskCategory, Int) -> Unit,
  onDismissCompletedBanner: () -> Unit,
  onDismissNotificationPrompt: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val extendedColors = LocalFocusExtendedColors.current

  val accentColor by animateColorAsState(
    targetValue = extendedColors.accentFor(timerState.mode),
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "mode_accent"
  )
  val containerColor by animateColorAsState(
    targetValue = extendedColors.containerFor(timerState.mode),
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "mode_container"
  )

  var showTaskPicker by remember { mutableStateOf(false) }
  var showAddTaskSheet by remember { mutableStateOf(false) }
  var showNotificationRationale by remember { mutableStateOf(false) }

  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { _ ->
    onDismissNotificationPrompt()
    onStartOrResume()
  }

  fun handleStartAction() {
    if (preferences.hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    val needsRationale = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !NotificationHelper.hasNotificationPermission(context) &&
      !preferences.notificationPromptDismissed &&
      timerState.status == TimerStatus.IDLE

    if (needsRationale) {
      showNotificationRationale = true
    } else {
      onStartOrResume()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier.widthIn(max = 560.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "FocusPulse",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Cycle ${timerState.completedFocusInCycle + if (timerState.mode == TimerMode.FOCUS) 1 else 0} of ${timerState.sessionsBeforeLongBreak}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Cycle progress dots
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          repeat(timerState.sessionsBeforeLongBreak) { idx ->
            val filled = idx < timerState.completedFocusInCycle
            Box(
              modifier = Modifier
                .size(if (filled) 10.dp else 8.dp)
                .clip(CircleShape)
                .background(
                  if (filled) accentColor else MaterialTheme.colorScheme.outline
                )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Mode Selector Segmented Pill
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          TimerMode.entries.forEach { mode ->
            val selected = timerState.mode == mode
            val enabled = timerState.status == TimerStatus.IDLE
            val chipBg by animateColorAsState(
              targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
              label = "mode_pill_bg"
            )
            val icon = when (mode) {
              TimerMode.FOCUS -> Icons.Rounded.Bolt
              TimerMode.SHORT_BREAK -> Icons.Outlined.Coffee
              TimerMode.LONG_BREAK -> Icons.Outlined.SelfImprovement
            }

            Surface(
              onClick = {
                if (enabled) {
                  if (preferences.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  onSelectMode(mode)
                }
              },
              enabled = enabled,
              shape = RoundedCornerShape(16.dp),
              color = chipBg,
              shadowElevation = if (selected) 2.dp else 0.dp,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("mode_tab_${mode.name.lowercase()}")
            ) {
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = when (mode) {
                    TimerMode.FOCUS -> "Focus"
                    TimerMode.SHORT_BREAK -> "Short"
                    TimerMode.LONG_BREAK -> "Long"
                  },
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Linked Task Tag Chip
      Surface(
        onClick = { showTaskPicker = true },
        shape = RoundedCornerShape(16.dp),
        color = if (timerState.activeTaskTitle != null) containerColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          width = 1.dp,
          color = if (timerState.activeTaskTitle != null) accentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("select_task_chip")
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Icon(
              imageVector = timerState.activeCategory?.icon() ?: Icons.Outlined.Timer,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = timerState.activeTaskTitle ?: "Tag a focus task (optional)",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = if (timerState.activeTaskTitle != null) FontWeight.SemiBold else FontWeight.Normal,
              color = if (timerState.activeTaskTitle != null) {
                MaterialTheme.colorScheme.onSurface
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          if (timerState.activeTaskTitle != null) {
            IconButton(
              onClick = { onAttachTask(null) },
              modifier = Modifier
                .size(36.dp)
                .testTag("clear_tagged_task_button")
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Clear tagged task",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      AnimatedVisibility(
        visible = timerState.lastCompletedBanner != null,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        timerState.lastCompletedBanner?.let { banner ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 12.dp)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Icon(
                  imageVector = Icons.Outlined.CheckCircle,
                  contentDescription = null,
                  tint = accentColor,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = banner,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              IconButton(
                onClick = onDismissCompletedBanner,
                modifier = Modifier.size(32.dp)
              ) {
                Icon(
                  imageVector = Icons.Outlined.Close,
                  contentDescription = "Dismiss banner",
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Hero Circular Chronometer
      val animatedProgress by animateFloatAsState(
        targetValue = timerState.progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "timer_sweep"
      )
      val trackColor = MaterialTheme.colorScheme.surfaceVariant
      val tickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
      val surfaceBg = MaterialTheme.colorScheme.surface

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(288.dp)
          .padding(8.dp)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val diameter = size.minDimension
          val radius = diameter / 2f
          val center = Offset(size.width / 2f, size.height / 2f)
          val strokeWidth = 14.dp.toPx()
          val arcRadius = radius - strokeWidth

          // Subtle ambient radial glow
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                accentColor.copy(alpha = if (timerState.status == TimerStatus.RUNNING) 0.16f else 0.08f),
                Color.Transparent
              ),
              center = center,
              radius = radius
            ),
            radius = radius,
            center = center
          )

          // Inner dial face
          drawCircle(
            color = surfaceBg,
            radius = arcRadius - strokeWidth * 0.7f,
            center = center
          )

          // Precision perimeter ticks
          val tickCount = 60
          for (i in 0 until tickCount) {
            val angleRad = (i * 6.0 - 90.0) * (PI / 180.0)
            val isMajor = i % 5 == 0
            val outerR = arcRadius - 12.dp.toPx()
            val innerR = outerR - if (isMajor) 8.dp.toPx() else 4.dp.toPx()
            val start = Offset(
              x = center.x + (innerR * cos(angleRad)).toFloat(),
              y = center.y + (innerR * sin(angleRad)).toFloat()
            )
            val end = Offset(
              x = center.x + (outerR * cos(angleRad)).toFloat(),
              y = center.y + (outerR * sin(angleRad)).toFloat()
            )
            drawLine(
              color = if (isMajor) accentColor.copy(alpha = 0.45f) else tickColor,
              start = start,
              end = end,
              strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
              cap = StrokeCap.Round
            )
          }

          // Background progress track
          drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
          )

          // Active progress sweep
          val sweep = (animatedProgress * 360f).coerceIn(0f, 360f)
          if (sweep > 0.5f) {
            drawArc(
              color = accentColor,
              startAngle = -90f,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
              size = Size(arcRadius * 2f, arcRadius * 2f),
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Luminous indicator orb at sweep head
            val headAngle = (-90.0 + sweep) * (PI / 180.0)
            val orbCenter = Offset(
              x = center.x + (arcRadius * cos(headAngle)).toFloat(),
              y = center.y + (arcRadius * sin(headAngle)).toFloat()
            )
            drawCircle(
              color = Color.White,
              radius = 4.dp.toPx(),
              center = orbCenter
            )
          }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = when (timerState.status) {
              TimerStatus.IDLE -> timerState.mode.displayName.uppercase()
              TimerStatus.RUNNING -> "IN SESSION"
              TimerStatus.PAUSED -> "PAUSED"
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp)
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = NotificationHelper.formatTime(timerState.remainingSeconds),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("timer_countdown_text")
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${timerState.totalSeconds / 60} min target",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Primary Tactile Control Row
      Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        FilledTonalIconButton(
          onClick = {
            if (preferences.hapticsEnabled) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onReset()
          },
          enabled = timerState.status != TimerStatus.IDLE,
          modifier = Modifier
            .size(54.dp)
            .minimumInteractiveComponentSize()
            .testTag("reset_timer_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.action_reset)
          )
        }

        Button(
          onClick = {
            if (timerState.status == TimerStatus.RUNNING) {
              if (preferences.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              }
              onPause()
            } else {
              handleStartAction()
            }
          },
          shape = RoundedCornerShape(28.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = Color.White
          ),
          modifier = Modifier
            .height(60.dp)
            .width(172.dp)
            .testTag("primary_timer_action_button")
        ) {
          Icon(
            imageVector = if (timerState.status == TimerStatus.RUNNING) {
              Icons.Rounded.Pause
            } else {
              Icons.Rounded.PlayArrow
            },
            contentDescription = null,
            modifier = Modifier.size(26.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = when (timerState.status) {
              TimerStatus.IDLE -> stringResource(R.string.action_start)
              TimerStatus.RUNNING -> stringResource(R.string.action_pause)
              TimerStatus.PAUSED -> stringResource(R.string.action_resume)
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        }

        FilledTonalIconButton(
          onClick = {
            if (preferences.hapticsEnabled) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onSkip()
          },
          modifier = Modifier
            .size(54.dp)
            .minimumInteractiveComponentSize()
            .testTag("skip_timer_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = stringResource(R.string.action_skip)
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }

  // Task Picker BottomSheet
  if (showTaskPicker) {
    val activeTasks = remember(tasks) { tasks.filter { !it.isCompleted } }
    ModalBottomSheet(onDismissRequest = { showTaskPicker = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Link a Focus Task",
            style = MaterialTheme.typography.headlineSmall
          )
          TextButton(
            onClick = {
              showTaskPicker = false
              showAddTaskSheet = true
            },
            modifier = Modifier.testTag("picker_new_task_button")
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("New Task")
          }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (activeTasks.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "No active tasks yet",
              style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Create a task to track how many deep work sessions you invest in it.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
              onClick = {
                showTaskPicker = false
                showAddTaskSheet = true
              }
            ) {
              Text("Add First Task")
            }
          }
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(280.dp)
          ) {
            items(activeTasks, key = { it.id }) { task ->
              val isSelected = task.id == timerState.activeTaskId
              val cat = TaskCategory.fromName(task.category)
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) containerColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = if (isSelected) BorderStroke(1.dp, accentColor) else null,
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    onAttachTask(task)
                    showTaskPicker = false
                  }
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(
                      imageVector = cat.icon(),
                      contentDescription = null,
                      tint = accentColor,
                      modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                      Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${cat.label} • ${task.completedPomodoros}/${task.estimatedPomodoros} sessions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  if (showAddTaskSheet) {
    AddTaskBottomSheet(
      onDismiss = { showAddTaskSheet = false },
      onSaveTask = { title, cat, est ->
        onCreateTask(title, cat, est)
      }
    )
  }

  // Android 13+ POST_NOTIFICATIONS Runtime Rationale Dialog
  if (showNotificationRationale) {
    AlertDialog(
      onDismissRequest = {
        showNotificationRationale = false
        onDismissNotificationPrompt()
        onStartOrResume()
      },
      icon = {
        Icon(
          imageVector = Icons.Outlined.NotificationsActive,
          contentDescription = null,
          tint = accentColor
        )
      },
      title = { Text(stringResource(R.string.notification_rationale_title)) },
      text = { Text(stringResource(R.string.notification_rationale_body)) },
      confirmButton = {
        Button(
          onClick = {
            showNotificationRationale = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onStartOrResume()
            }
          },
          modifier = Modifier.testTag("allow_notifications_button")
        ) {
          Text(stringResource(R.string.notification_rationale_allow))
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            showNotificationRationale = false
            onDismissNotificationPrompt()
            onStartOrResume()
          },
          modifier = Modifier.testTag("skip_notifications_button")
        ) {
          Text(stringResource(R.string.notification_rationale_later))
        }
      }
    )
  }
}
