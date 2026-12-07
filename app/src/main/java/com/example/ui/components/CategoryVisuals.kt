package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskCategory

fun TaskCategory.icon(): ImageVector = when (this) {
  TaskCategory.CODING -> Icons.Outlined.Code
  TaskCategory.STUDY -> Icons.Outlined.School
  TaskCategory.READING -> Icons.Outlined.AutoStories
  TaskCategory.WRITING -> Icons.Outlined.EditNote
  TaskCategory.DESIGN -> Icons.Outlined.Brush
  TaskCategory.GENERAL -> Icons.Outlined.FolderOpen
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTaskBottomSheet(
  initialCategory: TaskCategory = TaskCategory.CODING,
  onDismiss: () -> Unit,
  onSaveTask: (title: String, category: TaskCategory, estimatedPomodoros: Int) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(initialCategory) }
  var estimatedSessions by remember { mutableIntStateOf(2) }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .navigationBarsPadding()
        .imePadding()
    ) {
      Text(
        text = "New Focus Task",
        style = MaterialTheme.typography.headlineSmall
      )
      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = title,
        onValueChange = { title = it.take(80) },
        label = { Text("What are you focusing on?") },
        placeholder = { Text("e.g., Implement OAuth flow") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_title_input")
      )

      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "Category",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        TaskCategory.entries.forEach { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = category },
            label = { Text(category.label) },
            leadingIcon = {
              Icon(
                imageVector = category.icon(),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
            },
            modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Target Sessions",
            style = MaterialTheme.typography.titleSmall
          )
          Text(
            text = "$estimatedSessions Pomodoro${if (estimatedSessions > 1) "s" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { if (estimatedSessions > 1) estimatedSessions-- },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("decrease_est_sessions_button")
          ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease target sessions")
          }
          Text(
            text = "$estimatedSessions",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(28.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
          IconButton(
            onClick = { if (estimatedSessions < 12) estimatedSessions++ },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("increase_est_sessions_button")
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase target sessions")
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSaveTask(title.trim(), selectedCategory, estimatedSessions)
            onDismiss()
          }
        },
        enabled = title.isNotBlank(),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_task_button")
      ) {
        Text("Create Task")
      }
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
