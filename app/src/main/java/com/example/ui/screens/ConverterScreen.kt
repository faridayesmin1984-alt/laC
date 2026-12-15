package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.MeasureUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.ui.ConverterUiState
import com.example.ui.theme.TabularMonoFontFamily

@Composable
fun ConverterScreen(
  state: ConverterUiState,
  hapticsEnabled: Boolean,
  onSelectCategory: (UnitCategory) -> Unit,
  onSelectFromUnit: (MeasureUnit) -> Unit,
  onSelectToUnit: (MeasureUnit) -> Unit,
  onSwapUnits: () -> Unit,
  onInputChanged: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val units = remember(state.category) { UnitConverterEngine.unitsFor(state.category) }
  val clipboard = LocalClipboardManager.current
  val haptics = LocalHapticFeedback.current
  val copiedMsg = stringResource(R.string.copied_to_clipboard)

  var swapRotation by remember { mutableFloatStateOf(0f) }
  val animatedRotation by animateFloatAsState(
    targetValue = swapRotation,
    animationSpec = spring(stiffness = 400f),
    label = "swap_rotation",
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(UnitCategory.entries) { category ->
        FilterChip(
          selected = state.category == category,
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectCategory(category)
          },
          label = { Text(category.label) },
          modifier = Modifier.testTag("converter_cat_${category.name.lowercase()}"),
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // From Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.converter_from),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UnitSelectorDropdown(
              selected = state.fromUnit,
              options = units,
              onSelect = onSelectFromUnit,
              testTag = "converter_from_unit_button",
            )
          }

          OutlinedTextField(
            value = state.inputText,
            onValueChange = onInputChanged,
            singleLine = true,
            textStyle = MaterialTheme.typography.displayMedium.copy(
              fontFamily = TabularMonoFontFamily,
              fontSize = 30.sp,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            suffix = {
              Text(
                text = state.fromUnit.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("converter_input_field"),
          )
        }
      }

      // Swap Button
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        FilledTonalIconButton(
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            swapRotation += 180f
            onSwapUnits()
          },
          shape = CircleShape,
          modifier = Modifier
            .size(48.dp)
            .graphicsLayer { rotationZ = animatedRotation }
            .testTag("converter_swap_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.SwapVert,
            contentDescription = stringResource(R.string.action_swap),
          )
        }
      }

      // To Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.converter_to),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UnitSelectorDropdown(
              selected = state.toUnit,
              options = units,
              onSelect = onSelectToUnit,
              testTag = "converter_to_unit_button",
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = state.convertedText,
                style = MaterialTheme.typography.displayMedium.copy(
                  fontFamily = TabularMonoFontFamily,
                  fontSize = if (state.convertedText.length > 10) 26.sp else 34.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("converter_result_text"),
              )
              Text(
                text = "${state.toUnit.name} (${state.toUnit.symbol})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            IconButton(
              onClick = {
                clipboard.setText(AnnotatedString("${state.convertedText} ${state.toUnit.symbol}"))
                onShowMessage(copiedMsg)
              },
              modifier = Modifier.testTag("converter_copy_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.action_copy),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Quick Input Presets
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("1", "10", "50", "100", "1000").forEach { preset ->
          AssistChip(
            onClick = { onInputChanged(preset) },
            label = {
              Text(
                text = preset,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = TabularMonoFontFamily),
              )
            },
            modifier = Modifier
              .weight(1f)
              .testTag("converter_preset_$preset"),
          )
        }
      }
    }
  }
}

@Composable
private fun UnitSelectorDropdown(
  selected: MeasureUnit,
  options: List<MeasureUnit>,
  onSelect: (MeasureUnit) -> Unit,
  testTag: String,
) {
  var expanded by remember { mutableStateOf(false) }

  Box {
    FilledTonalButton(
      onClick = { expanded = true },
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
      modifier = Modifier.testTag(testTag),
    ) {
      Text(
        text = "${selected.name} (${selected.symbol})",
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Icon(
        imageVector = Icons.Outlined.ArrowDropDown,
        contentDescription = null,
      )
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      options.forEach { unit ->
        DropdownMenuItem(
          text = { Text("${unit.name} (${unit.symbol})") },
          onClick = {
            onSelect(unit)
            expanded = false
          },
        )
      }
    }
  }
}
