package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.ThemeMode
import com.example.data.model.TimerPreferences
import com.example.service.NotificationHelper

@Composable
fun SettingsScreen(
  preferences: TimerPreferences,
  onUpdateFocusMinutes: (Int) -> Unit,
  onUpdateShortBreakMinutes: (Int) -> Unit,
  onUpdateLongBreakMinutes: (Int) -> Unit,
  onUpdateSessionsBeforeLongBreak: (Int) -> Unit,
  onSetSoundEnabled: (Boolean) -> Unit,
  onSetVibrationEnabled: (Boolean) -> Unit,
  onSetHapticsEnabled: (Boolean) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var hasNotificationPermission by remember {
    mutableStateOf(NotificationHelper.hasNotificationPermission(context))
  }
  var showResetHistoryConfirm by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasNotificationPermission = granted
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(modifier = Modifier.widthIn(max = 680.dp)) {
      Text(
        text = "Settings & Privacy",
        style = MaterialTheme.typography.headlineMedium
      )
      Text(
        text = "Customize focus intervals, alerts, and appearance",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Timer Durations
      SettingsSectionCard(title = "Timer Durations", icon = Icons.Outlined.Timer) {
        DurationStepperRow(
          label = "Deep Focus",
          subtitle = "Standard Pomodoro sprint",
          valueText = "${preferences.focusMinutes} min",
          canDecrease = preferences.focusMinutes > 5,
          canIncrease = preferences.focusMinutes < 90,
          onDecrease = { onUpdateFocusMinutes((preferences.focusMinutes - 5).coerceAtLeast(5)) },
          onIncrease = { onUpdateFocusMinutes((preferences.focusMinutes + 5).coerceAtMost(90)) },
          tagPrefix = "focus_duration"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DurationStepperRow(
          label = "Short Break",
          subtitle = "Quick pause between sprints",
          valueText = "${preferences.shortBreakMinutes} min",
          canDecrease = preferences.shortBreakMinutes > 1,
          canIncrease = preferences.shortBreakMinutes < 30,
          onDecrease = { onUpdateShortBreakMinutes(preferences.shortBreakMinutes - 1) },
          onIncrease = { onUpdateShortBreakMinutes(preferences.shortBreakMinutes + 1) },
          tagPrefix = "short_break_duration"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DurationStepperRow(
          label = "Long Break",
          subtitle = "Restorative break after a full cycle",
          valueText = "${preferences.longBreakMinutes} min",
          canDecrease = preferences.longBreakMinutes > 5,
          canIncrease = preferences.longBreakMinutes < 60,
          onDecrease = { onUpdateLongBreakMinutes((preferences.longBreakMinutes - 5).coerceAtLeast(5)) },
          onIncrease = { onUpdateLongBreakMinutes((preferences.longBreakMinutes + 5).coerceAtMost(60)) },
          tagPrefix = "long_break_duration"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DurationStepperRow(
          label = "Long Break Interval",
          subtitle = "Focus sessions per cycle",
          valueText = "${preferences.sessionsBeforeLongBreak} sess",
          canDecrease = preferences.sessionsBeforeLongBreak > 2,
          canIncrease = preferences.sessionsBeforeLongBreak < 8,
          onDecrease = { onUpdateSessionsBeforeLongBreak(preferences.sessionsBeforeLongBreak - 1) },
          onIncrease = { onUpdateSessionsBeforeLongBreak(preferences.sessionsBeforeLongBreak + 1) },
          tagPrefix = "long_break_interval"
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Alerts & Permissions
      SettingsSectionCard(title = "Alerts & Notifications", icon = Icons.Outlined.Notifications) {
        ToggleSettingRow(
          icon = Icons.AutoMirrored.Outlined.VolumeUp,
          title = "Completion Sound",
          subtitle = "Play gentle chime when a session ends",
          checked = preferences.soundEnabled,
          onCheckedChange = onSetSoundEnabled,
          tag = "toggle_sound"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToggleSettingRow(
          icon = Icons.Outlined.Vibration,
          title = "Session Vibration",
          subtitle = "Vibrate on timer completion",
          checked = preferences.vibrationEnabled,
          onCheckedChange = onSetVibrationEnabled,
          tag = "toggle_vibration"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToggleSettingRow(
          icon = Icons.Outlined.Vibration,
          title = "Touch Haptics",
          subtitle = "Subtle tactile clicks on timer controls",
          checked = preferences.hapticsEnabled,
          onCheckedChange = onSetHapticsEnabled,
          tag = "toggle_haptics"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Lockscreen Countdown",
              style = MaterialTheme.typography.titleSmall
            )
            Text(
              text = if (hasNotificationPermission) {
                "Notification permission active"
              } else {
                "Allow notifications for lockscreen countdown"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          if (hasNotificationPermission) {
            Text(
              text = "Granted",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.SemiBold
            )
          } else {
            OutlinedButton(
              onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                  permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                  }
                  context.startActivity(intent)
                }
              },
              modifier = Modifier.testTag("grant_notifications_settings_button")
            ) {
              Text("Enable")
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Appearance
      SettingsSectionCard(title = "Appearance", icon = Icons.Outlined.Palette) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
              selected = preferences.themeMode == mode,
              onClick = { onSetThemeMode(mode) },
              shape = SegmentedButtonDefaults.itemShape(
                index = index,
                count = ThemeMode.entries.size
              ),
              modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
            ) {
              Text(mode.label)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // About & Privacy Policy Card
      SettingsSectionCard(title = stringResource(R.string.privacy_policy_title), icon = Icons.Outlined.PrivacyTip) {
        Row(
          verticalAlignment = Alignment.Top,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(
            imageVector = Icons.Outlined.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
              .padding(top = 2.dp)
              .size(20.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.privacy_policy_summary),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "FocusPulse v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          OutlinedButton(
            onClick = { showResetHistoryConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.testTag("reset_history_button")
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteSweep,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Clear History")
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showResetHistoryConfirm) {
    AlertDialog(
      onDismissRequest = { showResetHistoryConfirm = false },
      title = { Text("Clear Focus History?") },
      text = {
        Text("This permanently removes all locally saved focus session logs and resets your analytics streak. Your active tasks will remain.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onClearHistory()
            showResetHistoryConfirm = false
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_clear_history_button")
        ) {
          Text("Clear History")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetHistoryConfirm = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun DurationStepperRow(
  label: String,
  subtitle: String,
  valueText: String,
  canDecrease: Boolean,
  canIncrease: Boolean,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  tagPrefix: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = label, style = MaterialTheme.typography.titleSmall)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onDecrease,
        enabled = canDecrease,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("${tagPrefix}_decrease")
      ) {
        Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
      }
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.width(62.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
      )
      IconButton(
        onClick = onIncrease,
        enabled = canIncrease,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("${tagPrefix}_increase")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
      }
    }
  }
}

@Composable
private fun ToggleSettingRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag)
    )
  }
}
