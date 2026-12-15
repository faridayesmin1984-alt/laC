package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.TimerMode
import com.example.ui.TimerUiState
import com.example.ui.theme.TabularMonoFontFamily
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(
  state: TimerUiState,
  hapticsEnabled: Boolean,
  onModeChanged: (TimerMode) -> Unit,
  onToggleStopwatch: () -> Unit,
  onStopwatchLap: () -> Unit,
  onResetStopwatch: () -> Unit,
  onSetCountdownPreset: (Int) -> Unit,
  onAdjustCountdownMinutes: (Int) -> Unit,
  onToggleCountdown: () -> Unit,
  onResetCountdown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current

  LaunchedEffect(state.isCountdownFinished) {
    if (state.isCountdownFinished && hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = state.mode == TimerMode.STOPWATCH,
        onClick = { onModeChanged(TimerMode.STOPWATCH) },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        modifier = Modifier.testTag("timer_mode_stopwatch"),
      ) {
        Text(stringResource(R.string.timer_mode_stopwatch))
      }
      SegmentedButton(
        selected = state.mode == TimerMode.COUNTDOWN,
        onClick = { onModeChanged(TimerMode.COUNTDOWN) },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        modifier = Modifier.testTag("timer_mode_countdown"),
      ) {
        Text(stringResource(R.string.timer_mode_countdown))
      }
    }

    if (state.mode == TimerMode.STOPWATCH) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          Text(
            text = formatStopwatch(state.stopwatchMillis),
            style = MaterialTheme.typography.displayLarge.copy(
              fontFamily = TabularMonoFontFamily,
              fontSize = 46.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("stopwatch_display"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (state.isStopwatchRunning) onStopwatchLap() else onResetStopwatch()
              },
              enabled = state.stopwatchMillis > 0L,
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("stopwatch_secondary_button"),
            ) {
              Icon(
                imageVector = if (state.isStopwatchRunning) Icons.Outlined.Flag else Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = if (state.isStopwatchRunning) {
                  stringResource(R.string.timer_lap)
                } else {
                  stringResource(R.string.timer_reset)
                },
              )
            }

            Button(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleStopwatch()
              },
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("stopwatch_primary_button"),
            ) {
              Icon(
                imageVector = if (state.isStopwatchRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = when {
                  state.isStopwatchRunning -> stringResource(R.string.timer_pause)
                  state.stopwatchMillis > 0L -> stringResource(R.string.timer_resume)
                  else -> stringResource(R.string.timer_start)
                },
              )
            }
          }
        }
      }

      if (state.laps.isNotEmpty()) {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(state.laps, key = { it.index }) { lap ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Lap ${lap.index}",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "+${formatStopwatch(lap.lapMillis)}",
                  style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TabularMonoFontFamily),
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = formatStopwatch(lap.totalMillis),
                  style = MaterialTheme.typography.titleMedium.copy(fontFamily = TabularMonoFontFamily),
                )
              }
            }
          }
        }
      }
    } else {
      val progressTarget = if (state.countdownTotalMillis > 0L) {
        state.countdownRemainingMillis.toFloat() / state.countdownTotalMillis.toFloat()
      } else {
        0f
      }
      val progress by animateFloatAsState(targetValue = progressTarget, label = "countdown_progress")
      val trackColor = MaterialTheme.colorScheme.surfaceVariant
      val ringColor = if (state.isCountdownFinished) {
        MaterialTheme.colorScheme.secondary
      } else {
        MaterialTheme.colorScheme.primary
      }

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          Box(
            modifier = Modifier.size(210.dp),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val strokeWidth = 12.dp.toPx()
              drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
              )
              drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
              )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = formatCountdown(state.countdownRemainingMillis),
                style = MaterialTheme.typography.displayMedium.copy(
                  fontFamily = TabularMonoFontFamily,
                  fontSize = 38.sp,
                ),
                modifier = Modifier.testTag("countdown_display"),
              )
              AnimatedVisibility(visible = state.isCountdownFinished) {
                Text(
                  text = stringResource(R.string.timer_done),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilledTonalIconButton(
              onClick = { onAdjustCountdownMinutes(-1) },
              enabled = !state.isCountdownRunning,
              modifier = Modifier
                .size(48.dp)
                .testTag("countdown_minus_1m"),
            ) {
              Icon(imageVector = Icons.Outlined.Remove, contentDescription = "Subtract 1 minute")
            }

            Text(
              text = "${state.countdownTotalMillis / 60_000L} min",
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = TabularMonoFontFamily),
            )

            FilledTonalIconButton(
              onClick = { onAdjustCountdownMinutes(1) },
              enabled = !state.isCountdownRunning,
              modifier = Modifier
                .size(48.dp)
                .testTag("countdown_plus_1m"),
            ) {
              Icon(imageVector = Icons.Outlined.Add, contentDescription = "Add 1 minute")
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            listOf(1, 5, 15, 25, 45).forEach { mins ->
              FilterChip(
                selected = state.countdownTotalMillis == mins * 60_000L,
                onClick = { onSetCountdownPreset(mins) },
                enabled = !state.isCountdownRunning,
                label = { Text("${mins}m") },
                modifier = Modifier.testTag("countdown_preset_${mins}m"),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FilledTonalButton(
              onClick = onResetCountdown,
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("countdown_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(stringResource(R.string.timer_reset))
            }

            Button(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleCountdown()
              },
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("countdown_primary_button"),
            ) {
              Icon(
                imageVector = if (state.isCountdownRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = if (state.isCountdownRunning) {
                  stringResource(R.string.timer_pause)
                } else {
                  stringResource(R.string.timer_start)
                },
              )
            }
          }
        }
      }
    }
  }
}

private fun formatStopwatch(millis: Long): String {
  val totalSeconds = millis / 1000L
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  val centiseconds = (millis % 1000L) / 10L
  return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centiseconds)
}

private fun formatCountdown(millis: Long): String {
  val totalSeconds = (millis + 999L) / 1000L
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0L) {
    String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}
