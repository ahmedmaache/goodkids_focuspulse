package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AnalyticsSummary
import com.example.data.model.DailyFocusPoint
import com.example.ui.components.icon
import com.example.ui.theme.LocalFocusExtendedColors

@Composable
fun AnalyticsScreen(
  analytics: AnalyticsSummary,
  modifier: Modifier = Modifier
) {
  val extendedColors = LocalFocusExtendedColors.current

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(modifier = Modifier.widthIn(max = 680.dp)) {
      Text(
        text = "Focus Analytics",
        style = MaterialTheme.typography.headlineMedium
      )
      Text(
        text = "100% stored locally on your device",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Summary Cards Grid (Today, Sessions, Streak)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        MetricSummaryCard(
          label = "Today",
          value = "${analytics.todayMinutes}m",
          subValue = "${analytics.todaySessions} sess",
          icon = Icons.Outlined.Schedule,
          accentColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .weight(1f)
            .testTag("metric_today_card")
        )
        MetricSummaryCard(
          label = "Total",
          value = "${analytics.totalCompletedSessions}",
          subValue = "${analytics.totalFocusMinutes}m total",
          icon = Icons.Outlined.CheckCircle,
          accentColor = MaterialTheme.colorScheme.secondary,
          modifier = Modifier
            .weight(1f)
            .testTag("metric_total_card")
        )
        MetricSummaryCard(
          label = "Streak",
          value = "${analytics.currentStreakDays}d",
          subValue = if (analytics.currentStreakDays == 1) "day active" else "days active",
          icon = Icons.Outlined.LocalFireDepartment,
          accentColor = extendedColors.streakGold,
          modifier = Modifier
            .weight(1f)
            .testTag("metric_streak_card")
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 7-Day Weekly Bar Chart Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("weekly_chart_card")
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Last 7 Days",
                style = MaterialTheme.typography.titleMedium
              )
              Text(
                text = "${analytics.weeklyMinutes} focus minutes this week",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer
            ) {
              Text(
                text = "Daily Min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          if (analytics.weeklyPoints.all { it.focusMinutes == 0 }) {
            EmptyChartPlaceholder()
          } else {
            WeeklyFocusBarChart(points = analytics.weeklyPoints)
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Category Breakdown
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("category_breakdown_card")
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "Focus by Category",
            style = MaterialTheme.typography.titleMedium
          )
          Spacer(modifier = Modifier.height(12.dp))

          if (analytics.categoryBreakdown.isEmpty()) {
            Text(
              text = "Complete a focus session to see how your deep work is distributed across categories.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          } else {
            val maxMinutes = analytics.categoryBreakdown.maxOf { it.minutes }.coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              analytics.categoryBreakdown.forEach { item ->
                Column {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = item.category.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.titleSmall
                      )
                    }
                    Text(
                      text = "${item.minutes}m (${item.sessions})",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  LinearProgressIndicator(
                    progress = { (item.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(8.dp)
                      .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun MetricSummaryCard(
  label: String,
  value: String,
  subValue: String,
  icon: ImageVector,
  accentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = 0.14f))
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = subValue,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun WeeklyFocusBarChart(points: List<DailyFocusPoint>) {
  val maxVal = (points.maxOfOrNull { it.focusMinutes } ?: 0).coerceAtLeast(25)
  val primaryColor = MaterialTheme.colorScheme.primary
  val mutedBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
  val emptyTrackColor = MaterialTheme.colorScheme.surfaceVariant
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      points.forEach { point ->
        Text(
          text = if (point.focusMinutes > 0) "${point.focusMinutes}" else "",
          style = MaterialTheme.typography.labelSmall,
          color = if (point.isToday) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f)
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))

    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(150.dp)
    ) {
      val gridLines = 3
      val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
      for (i in 0..gridLines) {
        val y = size.height * (i.toFloat() / gridLines.toFloat())
        drawLine(
          color = gridColor,
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1.dp.toPx(),
          pathEffect = if (i < gridLines) dashEffect else null
        )
      }

      if (points.isNotEmpty()) {
        val slotWidth = size.width / points.size
        val barWidth = (slotWidth * 0.44f).coerceAtMost(28.dp.toPx())
        points.forEachIndexed { idx, point ->
          val cx = slotWidth * idx + slotWidth / 2f
          val left = cx - barWidth / 2f
          val ratio = (point.focusMinutes.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
          val barHeight = if (point.focusMinutes > 0) {
            (size.height * ratio).coerceAtLeast(10.dp.toPx())
          } else {
            6.dp.toPx()
          }
          val top = size.height - barHeight
          drawRoundRect(
            color = when {
              point.focusMinutes == 0 -> emptyTrackColor
              point.isToday -> primaryColor
              else -> mutedBarColor
            },
            topLeft = Offset(left, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      points.forEach { point ->
        Text(
          text = if (point.isToday) "Today" else point.shortLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Normal,
          color = if (point.isToday) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@Composable
private fun EmptyChartPlaceholder() {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(
      imageVector = Icons.Outlined.BarChart,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
      modifier = Modifier.size(40.dp)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "No sessions recorded this week",
      style = MaterialTheme.typography.titleSmall
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Start a Deep Focus timer to see your daily focus minutes appear here.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center
    )
  }
}
