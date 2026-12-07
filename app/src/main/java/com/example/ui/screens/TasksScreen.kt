package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.automirrored.outlined.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FocusTaskEntity
import com.example.data.model.TaskCategory
import com.example.ui.components.AddTaskBottomSheet
import com.example.ui.components.icon

@Composable
fun TasksScreen(
  tasks: List<FocusTaskEntity>,
  activeTaskId: Long?,
  hapticsEnabled: Boolean,
  onAddTask: (String, TaskCategory, Int) -> Unit,
  onToggleTask: (FocusTaskEntity) -> Unit,
  onDeleteTask: (Long) -> Unit,
  onClearCompleted: () -> Unit,
  onStartFocusWithTask: (FocusTaskEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  val haptics = LocalHapticFeedback.current
  var selectedFilter by remember { mutableStateOf<TaskCategory?>(null) }
  var showAddSheet by remember { mutableStateOf(false) }

  val filteredTasks = remember(tasks, selectedFilter) {
    if (selectedFilter == null) tasks else tasks.filter {
      TaskCategory.fromName(it.category) == selectedFilter
    }
  }
  val activeTasks = remember(filteredTasks) { filteredTasks.filter { !it.isCompleted } }
  val completedTasks = remember(filteredTasks) { filteredTasks.filter { it.isCompleted } }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color.Transparent,
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddSheet = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("add_task_fab")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add focus task")
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp)
      ) {
        // Screen Header
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
          Text(
            text = "Focus Tasks",
            style = MaterialTheme.typography.headlineMedium
          )
          Text(
            text = "${activeTasks.size} active • ${completedTasks.size} completed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Category Filter Row
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            FilterChip(
              selected = selectedFilter == null,
              onClick = { selectedFilter = null },
              label = { Text("All") },
              modifier = Modifier.testTag("filter_all")
            )
          }
          items(TaskCategory.entries) { category ->
            FilterChip(
              selected = selectedFilter == category,
              onClick = {
                selectedFilter = if (selectedFilter == category) null else category
              },
              label = { Text(category.label) },
              leadingIcon = {
                Icon(
                  imageVector = category.icon(),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
              },
              modifier = Modifier.testTag("filter_${category.name.lowercase()}")
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredTasks.isEmpty()) {
          EmptyTasksState(
            hasFilter = selectedFilter != null,
            onQuickCreate = { title, category, est ->
              onAddTask(title, category, est)
            },
            onOpenCreateSheet = { showAddSheet = true }
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(activeTasks, key = { it.id }) { task ->
              FocusTaskCard(
                task = task,
                isLinkedToTimer = task.id == activeTaskId,
                onToggle = {
                  if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  onToggleTask(task)
                },
                onFocusNow = { onStartFocusWithTask(task) },
                onDelete = { onDeleteTask(task.id) }
              )
            }

            if (completedTasks.isNotEmpty()) {
              item {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Completed (${completedTasks.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  TextButton(
                    onClick = onClearCompleted,
                    modifier = Modifier.testTag("clear_completed_tasks_button")
                  ) {
                    Text("Clear All")
                  }
                }
              }

              items(completedTasks, key = { it.id }) { task ->
                FocusTaskCard(
                  task = task,
                  isLinkedToTimer = false,
                  onToggle = {
                    if (hapticsEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onToggleTask(task)
                  },
                  onFocusNow = {},
                  onDelete = { onDeleteTask(task.id) }
                )
              }
            }
          }
        }
      }
    }
  }

  if (showAddSheet) {
    AddTaskBottomSheet(
      initialCategory = selectedFilter ?: TaskCategory.CODING,
      onDismiss = { showAddSheet = false },
      onSaveTask = onAddTask
    )
  }
}

@Composable
private fun FocusTaskCard(
  task: FocusTaskEntity,
  isLinkedToTimer: Boolean,
  onToggle: () -> Unit,
  onFocusNow: () -> Unit,
  onDelete: () -> Unit
) {
  val category = TaskCategory.fromName(task.category)
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isLinkedToTimer) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      width = 1.dp,
      color = if (isLinkedToTimer) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      }
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("task_card_${task.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(
        checked = task.isCompleted,
        onCheckedChange = { onToggle() },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("task_checkbox_${task.id}")
      )

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = task.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
          color = if (task.isCompleted) {
            MaterialTheme.colorScheme.onSurfaceVariant
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Icon(
              imageVector = category.icon(),
              contentDescription = null,
              modifier = Modifier.size(13.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = category.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Pomodoro progress dots
          Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            val totalDots = task.estimatedPomodoros.coerceAtMost(6)
            repeat(totalDots) { i ->
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(
                    if (i < task.completedPomodoros) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.outline
                    }
                  )
              )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = "${task.completedPomodoros}/${task.estimatedPomodoros}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      AnimatedVisibility(visible = !task.isCompleted) {
        FilledTonalButton(
          onClick = onFocusNow,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .height(38.dp)
            .testTag("focus_task_button_${task.id}")
        ) {
          Icon(
            imageVector = if (isLinkedToTimer) Icons.Outlined.CheckCircle else Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (isLinkedToTimer) "Linked" else "Focus",
            style = MaterialTheme.typography.labelMedium
          )
        }
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("delete_task_button_${task.id}")
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete task",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun EmptyTasksState(
  hasFilter: Boolean,
  onQuickCreate: (String, TaskCategory, Int) -> Unit,
  onOpenCreateSheet: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 28.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(68.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.PlaylistAddCheck,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(34.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = if (hasFilter) "No tasks in this category" else "Plan your deep work",
      style = MaterialTheme.typography.titleLarge
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Add focused tasks and link them to your Pomodoro timer to track every session.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
    Spacer(modifier = Modifier.height(20.dp))

    if (!hasFilter) {
      Text(
        text = "Quick Templates",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(10.dp))
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        listOf(
          Triple("Deep Coding Sprint", TaskCategory.CODING, 3),
          Triple("Study & Practice", TaskCategory.STUDY, 2),
          Triple("Focused Reading", TaskCategory.READING, 1)
        ).forEach { (label, cat, est) ->
          OutlinedButton(
            onClick = { onQuickCreate(label, cat, est) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(cat.icon(), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("+ $label ($est session${if (est > 1) "s" else ""})")
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }

    TextButton(onClick = onOpenCreateSheet) {
      Text("Create Custom Task")
    }
  }
}
