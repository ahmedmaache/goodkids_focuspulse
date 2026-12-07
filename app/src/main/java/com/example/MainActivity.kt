package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.FocusPulseViewModel
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.FocusPulseTheme

const val ROUTE_TIMER = "timer"
const val ROUTE_TASKS = "tasks"
const val ROUTE_ANALYTICS = "analytics"
const val ROUTE_SETTINGS = "settings"

private data class FocusDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector
)

private val destinations = listOf(
  FocusDestination(
    route = ROUTE_TIMER,
    labelRes = R.string.nav_timer,
    selectedIcon = Icons.Filled.Timer,
    unselectedIcon = Icons.Outlined.Timer
  ),
  FocusDestination(
    route = ROUTE_TASKS,
    labelRes = R.string.nav_tasks,
    selectedIcon = Icons.Filled.Checklist,
    unselectedIcon = Icons.Outlined.Checklist
  ),
  FocusDestination(
    route = ROUTE_ANALYTICS,
    labelRes = R.string.nav_analytics,
    selectedIcon = Icons.Filled.BarChart,
    unselectedIcon = Icons.Outlined.BarChart
  ),
  FocusDestination(
    route = ROUTE_SETTINGS,
    labelRes = R.string.nav_settings,
    selectedIcon = Icons.Filled.Settings,
    unselectedIcon = Icons.Outlined.Settings
  )
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: FocusPulseViewModel = viewModel(
        factory = FocusPulseViewModel.Factory(application)
      )
      val preferences by viewModel.preferences.collectAsStateWithLifecycle()

      FocusPulseTheme(themeMode = preferences.themeMode) {
        FocusPulseRoot(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun FocusPulseRoot(viewModel: FocusPulseViewModel) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination

  val timerState by viewModel.timerState.collectAsStateWithLifecycle()
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val tasks by viewModel.tasks.collectAsStateWithLifecycle()
  val analytics by viewModel.analytics.collectAsStateWithLifecycle()
  val context = LocalContext.current

  fun navigateTo(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    if (useNavigationRail) {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface
          ) {
            destinations.forEach { dest ->
              val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTo(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${dest.route}")
              )
            }
          }

          FocusNavHost(
            navController = navController,
            viewModel = viewModel,
            timerState = timerState,
            preferences = preferences,
            tasks = tasks,
            analytics = analytics,
            onNavigateToTimer = { navigateTo(ROUTE_TIMER) },
            context = context,
            modifier = Modifier.weight(1f)
          )
        }
      }
    } else {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars
          ) {
            destinations.forEach { dest ->
              val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTo(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${dest.route}")
              )
            }
          }
        }
      ) { innerPadding ->
        FocusNavHost(
          navController = navController,
          viewModel = viewModel,
          timerState = timerState,
          preferences = preferences,
          tasks = tasks,
          analytics = analytics,
          onNavigateToTimer = { navigateTo(ROUTE_TIMER) },
          context = context,
          modifier = Modifier.padding(innerPadding)
        )
      }
    }
  }
}

@Composable
private fun FocusNavHost(
  navController: NavHostController,
  viewModel: FocusPulseViewModel,
  timerState: com.example.service.TimerEngineState,
  preferences: com.example.data.model.TimerPreferences,
  tasks: List<com.example.data.local.FocusTaskEntity>,
  analytics: com.example.data.model.AnalyticsSummary,
  onNavigateToTimer: () -> Unit,
  context: android.content.Context,
  modifier: Modifier = Modifier
) {
  NavHost(
    navController = navController,
    startDestination = ROUTE_TIMER,
    modifier = modifier.fillMaxSize()
  ) {
    composable(ROUTE_TIMER) {
      TimerScreen(
        timerState = timerState,
        preferences = preferences,
        tasks = tasks,
        onSelectMode = viewModel::selectMode,
        onStartOrResume = { viewModel.startOrResumeTimer(context) },
        onPause = { viewModel.pauseTimer(context) },
        onReset = { viewModel.resetTimer(context) },
        onSkip = { viewModel.skipSession(context) },
        onAttachTask = viewModel::attachTask,
        onCreateTask = viewModel::addTask,
        onDismissCompletedBanner = viewModel::clearCompletedBanner,
        onDismissNotificationPrompt = viewModel::dismissNotificationPrompt
      )
    }

    composable(ROUTE_TASKS) {
      TasksScreen(
        tasks = tasks,
        activeTaskId = timerState.activeTaskId,
        hapticsEnabled = preferences.hapticsEnabled,
        onAddTask = viewModel::addTask,
        onToggleTask = viewModel::toggleTaskCompleted,
        onDeleteTask = viewModel::deleteTask,
        onClearCompleted = viewModel::clearCompletedTasks,
        onStartFocusWithTask = { task ->
          viewModel.attachTask(task)
          onNavigateToTimer()
        }
      )
    }

    composable(ROUTE_ANALYTICS) {
      AnalyticsScreen(analytics = analytics)
    }

    composable(ROUTE_SETTINGS) {
      SettingsScreen(
        preferences = preferences,
        onUpdateFocusMinutes = viewModel::updateFocusMinutes,
        onUpdateShortBreakMinutes = viewModel::updateShortBreakMinutes,
        onUpdateLongBreakMinutes = viewModel::updateLongBreakMinutes,
        onUpdateSessionsBeforeLongBreak = viewModel::updateSessionsBeforeLongBreak,
        onSetSoundEnabled = viewModel::setSoundEnabled,
        onSetVibrationEnabled = viewModel::setVibrationEnabled,
        onSetHapticsEnabled = viewModel::setHapticsEnabled,
        onSetThemeMode = viewModel::setThemeMode,
        onClearHistory = viewModel::clearAllSessionHistory
      )
    }
  }
}
