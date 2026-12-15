package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.SplitterUiState
import com.example.ui.theme.TabularMonoFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitterScreen(
  state: SplitterUiState,
  hapticsEnabled: Boolean,
  onBillChanged: (String) -> Unit,
  onTipPercentChanged: (Int) -> Unit,
  onPeopleCountChanged: (Int) -> Unit,
  onRoundUpToggled: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current

  fun formatMoney(amount: Double): String = String.format(Locale.US, "%.2f", amount)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Summary Hero Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
      ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.splitter_per_person),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Text(
              text = formatMoney(state.result.perPersonAmount),
              style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = TabularMonoFontFamily,
                fontSize = 42.sp,
              ),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.testTag("splitter_per_person_text"),
            )
          }

          IconButton(
            onClick = {
              val summary = buildString {
                appendLine("PocketKit Bill Split")
                appendLine("Bill: ${formatMoney(state.result.billAmount)}")
                appendLine("Tip (${state.tipPercent}%): ${formatMoney(state.result.tipAmount)}")
                appendLine("Total: ${formatMoney(state.result.totalAmount)}")
                append("Split (${state.peopleCount} people): ${formatMoney(state.result.perPersonAmount)} each")
              }
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, summary)
              }
              context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.action_share)))
            },
            modifier = Modifier.testTag("splitter_share_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "${stringResource(R.string.splitter_tip_amount)} (${state.tipPercent}%)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
            )
            Text(
              text = formatMoney(state.result.tipAmount),
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = TabularMonoFontFamily),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.testTag("splitter_tip_text"),
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = stringResource(R.string.splitter_total_amount),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
            )
            Text(
              text = formatMoney(state.result.totalAmount),
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = TabularMonoFontFamily),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.testTag("splitter_total_text"),
            )
          }
        }
      }
    }

    // Inputs Card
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
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        OutlinedTextField(
          value = state.billText,
          onValueChange = onBillChanged,
          label = { Text(stringResource(R.string.splitter_bill_label)) },
          singleLine = true,
          textStyle = MaterialTheme.typography.headlineMedium.copy(fontFamily = TabularMonoFontFamily),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("splitter_bill_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.splitter_tip_label),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "${state.tipPercent}%",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = TabularMonoFontFamily,
                fontWeight = FontWeight.Bold,
              ),
              color = MaterialTheme.colorScheme.primary,
            )
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            listOf(0, 5, 10, 15, 18, 20).forEach { tip ->
              FilterChip(
                selected = state.tipPercent == tip,
                onClick = {
                  if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onTipPercentChanged(tip)
                },
                label = { Text("$tip%") },
                modifier = Modifier.testTag("splitter_tip_chip_$tip"),
              )
            }
          }

          Slider(
            value = state.tipPercent.toFloat(),
            onValueChange = { onTipPercentChanged(it.roundToInt()) },
            valueRange = 0f..35f,
            modifier = Modifier.testTag("splitter_tip_slider"),
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.splitter_people_label),
            style = MaterialTheme.typography.titleMedium,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            FilledTonalIconButton(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPeopleCountChanged(-1)
              },
              enabled = state.peopleCount > 1,
              modifier = Modifier
                .size(48.dp)
                .testTag("splitter_people_minus"),
            ) {
              Icon(imageVector = Icons.Outlined.Remove, contentDescription = "Decrease people")
            }
            Text(
              text = state.peopleCount.toString(),
              style = MaterialTheme.typography.headlineMedium.copy(fontFamily = TabularMonoFontFamily),
              modifier = Modifier.testTag("splitter_people_count"),
            )
            FilledTonalIconButton(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPeopleCountChanged(1)
              },
              enabled = state.peopleCount < 30,
              modifier = Modifier
                .size(48.dp)
                .testTag("splitter_people_plus"),
            ) {
              Icon(imageVector = Icons.Outlined.Add, contentDescription = "Increase people")
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.splitter_round_up),
            style = MaterialTheme.typography.bodyLarge,
          )
          Switch(
            checked = state.roundUpPerPerson,
            onCheckedChange = onRoundUpToggled,
            modifier = Modifier.testTag("splitter_round_up_switch"),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
  }
}
