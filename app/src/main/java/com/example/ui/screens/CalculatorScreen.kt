package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CalculatorUiState
import com.example.ui.HistoryItem
import com.example.ui.theme.TabularMonoFontFamily

private enum class KeyRole {
  DIGIT,
  OPERATOR,
  ACTION,
  EQUALS,
}

private data class CalcKey(
  val label: String,
  val role: KeyRole,
  val tag: String,
  val action: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
  state: CalculatorUiState,
  hapticsEnabled: Boolean,
  onInput: (String) -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  onUseHistory: (HistoryItem) -> Unit,
  onClearHistory: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val clipboard = LocalClipboardManager.current
  val copiedMsg = stringResource(R.string.copied_to_clipboard)
  var showHistorySheet by remember { mutableStateOf(false) }

  fun performTap(block: () -> Unit) {
    if (hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    block()
  }

  val rows = remember(onInput, onClear, onToggleSign, onBackspace, onEquals) {
    listOf(
      listOf(
        CalcKey("AC", KeyRole.ACTION, "calc_clear_button") { performTap(onClear) },
        CalcKey("( )", KeyRole.ACTION, "calc_paren_button") {
          performTap {
            val openCount = state.expression.count { it == '(' }
            val closeCount = state.expression.count { it == ')' }
            val last = state.expression.lastOrNull()
            val token = if (openCount > closeCount && (last?.isDigit() == true || last == ')')) ")" else "("
            onInput(token)
          }
        },
        CalcKey("%", KeyRole.ACTION, "calc_percent_button") { performTap { onInput("%") } },
        CalcKey("÷", KeyRole.OPERATOR, "calc_divide_button") { performTap { onInput("÷") } },
      ),
      listOf(
        CalcKey("7", KeyRole.DIGIT, "calc_7_button") { performTap { onInput("7") } },
        CalcKey("8", KeyRole.DIGIT, "calc_8_button") { performTap { onInput("8") } },
        CalcKey("9", KeyRole.DIGIT, "calc_9_button") { performTap { onInput("9") } },
        CalcKey("×", KeyRole.OPERATOR, "calc_multiply_button") { performTap { onInput("×") } },
      ),
      listOf(
        CalcKey("4", KeyRole.DIGIT, "calc_4_button") { performTap { onInput("4") } },
        CalcKey("5", KeyRole.DIGIT, "calc_5_button") { performTap { onInput("5") } },
        CalcKey("6", KeyRole.DIGIT, "calc_6_button") { performTap { onInput("6") } },
        CalcKey("−", KeyRole.OPERATOR, "calc_minus_button") { performTap { onInput("−") } },
      ),
      listOf(
        CalcKey("1", KeyRole.DIGIT, "calc_1_button") { performTap { onInput("1") } },
        CalcKey("2", KeyRole.DIGIT, "calc_2_button") { performTap { onInput("2") } },
        CalcKey("3", KeyRole.DIGIT, "calc_3_button") { performTap { onInput("3") } },
        CalcKey("+", KeyRole.OPERATOR, "calc_plus_button") { performTap { onInput("+") } },
      ),
      listOf(
        CalcKey("+/−", KeyRole.DIGIT, "calc_sign_button") { performTap(onToggleSign) },
        CalcKey("0", KeyRole.DIGIT, "calc_0_button") { performTap { onInput("0") } },
        CalcKey(".", KeyRole.DIGIT, "calc_dot_button") { performTap { onInput(".") } },
        CalcKey("=", KeyRole.EQUALS, "calc_equals_button") { performTap(onEquals) },
      ),
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val secondaryGlow = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)

    // Display Card with subtle ambient gradient and readout actions
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .weight(0.36f),
      shape = RoundedCornerShape(28.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .drawBehind {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(primaryGlow, Color.Transparent),
                center = Offset(size.width * 0.9f, size.height * 0.15f),
                radius = size.width * 0.65f,
              ),
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(secondaryGlow, Color.Transparent),
                center = Offset(size.width * 0.1f, size.height * 0.85f),
                radius = size.width * 0.5f,
              ),
            )
          }
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = { showHistorySheet = true },
              modifier = Modifier.testTag("calc_history_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = stringResource(R.string.action_history),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = {
                clipboard.setText(AnnotatedString(state.livePreview))
                onShowMessage(copiedMsg)
              },
              modifier = Modifier.testTag("calc_copy_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.action_copy),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          IconButton(
            onClick = { performTap(onBackspace) },
            enabled = state.expression.isNotEmpty(),
            modifier = Modifier.testTag("calc_backspace_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.Backspace,
              contentDescription = "Backspace",
              tint = if (state.expression.isNotEmpty()) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
              },
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = state.expression.ifEmpty { " " },
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = TabularMonoFontFamily,
              fontSize = 22.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("calc_expression_text"),
          )

          Spacer(modifier = Modifier.height(6.dp))

          AnimatedVisibility(visible = state.errorMessage != null) {
            Text(
              text = state.errorMessage.orEmpty(),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(bottom = 4.dp),
            )
          }

          Text(
            text = state.livePreview,
            style = MaterialTheme.typography.displayLarge.copy(
              fontSize = when {
                state.livePreview.length > 13 -> 30.sp
                state.livePreview.length > 9 -> 38.sp
                else -> 46.sp
              },
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("calc_display"),
          )
        }
      }
    }

    // Keypad Grid
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .weight(0.64f),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      rows.forEach { rowKeys ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          rowKeys.forEach { key ->
            CalculatorKeyButton(
              key = key,
              modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            )
          }
        }
      }
    }
  }

  if (showHistorySheet) {
    ModalBottomSheet(
      onDismissRequest = { showHistorySheet = false },
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.calculator_history_title),
            style = MaterialTheme.typography.titleLarge,
          )
          if (state.history.isNotEmpty()) {
            TextButton(onClick = onClearHistory) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(stringResource(R.string.action_clear))
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.history.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_empty_history_1797315552789),
              contentDescription = stringResource(R.string.calculator_empty_history),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(140.dp)
                .clip(RoundedCornerShape(20.dp)),
            )
            Text(
              text = stringResource(R.string.calculator_empty_history),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(280.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(state.history, key = { it.id }) { item ->
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .clickable {
                    onUseHistory(item)
                    showHistorySheet = false
                  },
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                  horizontalAlignment = Alignment.End,
                ) {
                  Text(
                    text = item.expression,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TabularMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "= ${item.result}",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = TabularMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
              HorizontalDivider(color = Color.Transparent, modifier = Modifier.height(2.dp))
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun CalculatorKeyButton(
  key: CalcKey,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "key_scale",
  )

  val containerColor = when (key.role) {
    KeyRole.DIGIT -> MaterialTheme.colorScheme.surfaceVariant
    KeyRole.OPERATOR -> MaterialTheme.colorScheme.primaryContainer
    KeyRole.ACTION -> MaterialTheme.colorScheme.secondaryContainer
    KeyRole.EQUALS -> MaterialTheme.colorScheme.primary
  }
  val contentColor = when (key.role) {
    KeyRole.DIGIT -> MaterialTheme.colorScheme.onSurface
    KeyRole.OPERATOR -> MaterialTheme.colorScheme.onPrimaryContainer
    KeyRole.ACTION -> MaterialTheme.colorScheme.onSecondaryContainer
    KeyRole.EQUALS -> MaterialTheme.colorScheme.onPrimary
  }

  Surface(
    onClick = key.action,
    interactionSource = interactionSource,
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .testTag(key.tag),
    shape = RoundedCornerShape(22.dp),
    color = containerColor,
    contentColor = contentColor,
    tonalElevation = if (key.role == KeyRole.DIGIT) 1.dp else 0.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = key.label,
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = if (key.role == KeyRole.DIGIT) TabularMonoFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
          fontSize = if (key.label.length > 2) 18.sp else 24.sp,
          fontWeight = FontWeight.SemiBold,
        ),
      )
    }
  }
}
