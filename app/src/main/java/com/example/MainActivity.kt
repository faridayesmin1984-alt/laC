package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PocketKitViewModel
import com.example.ui.ToolTab
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.SplitterScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.PocketKitTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PocketKitApp()
    }
  }
}

private data class NavDestination(
  val tab: ToolTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketKitApp(
  viewModel: PocketKitViewModel = viewModel(),
) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val calculatorState by viewModel.calculatorState.collectAsStateWithLifecycle()
  val converterState by viewModel.converterState.collectAsStateWithLifecycle()
  val splitterState by viewModel.splitterState.collectAsStateWithLifecycle()
  val timerState by viewModel.timerState.collectAsStateWithLifecycle()

  var showSettings by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val destinations = remember {
    listOf(
      NavDestination(
        tab = ToolTab.CALCULATOR,
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculator",
      ),
      NavDestination(
        tab = ToolTab.CONVERTER,
        labelRes = R.string.nav_converter,
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_converter",
      ),
      NavDestination(
        tab = ToolTab.SPLITTER,
        labelRes = R.string.nav_splitter,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_splitter",
      ),
      NavDestination(
        tab = ToolTab.TIMER,
        labelRes = R.string.nav_timer,
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_timer",
      ),
    )
  }

  // Return to primary Calculator tab on hardware back press from secondary tabs
  BackHandler(enabled = currentTab != ToolTab.CALCULATOR) {
    viewModel.selectTab(ToolTab.CALCULATOR)
  }

  PocketKitTheme(themeMode = preferences.themeMode) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 600.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          CenterAlignedTopAppBar(
            title = {
              val titleRes = destinations.first { it.tab == currentTab }.labelRes
              Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleLarge,
              )
            },
            actions = {
              IconButton(
                onClick = { showSettings = true },
                modifier = Modifier.testTag("top_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Settings,
                  contentDescription = stringResource(R.string.action_settings),
                )
              }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar {
              destinations.forEach { dest ->
                val selected = currentTab == dest.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useRail) {
            NavigationRail(modifier = Modifier.fillMaxHeight()) {
              destinations.forEach { dest ->
                val selected = currentTab == dest.tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
          ) {
            AnimatedContent(
              targetState = currentTab,
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "tab_content",
              modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            ) { tab ->
              val showMessage: (String) -> Unit = { msg ->
                scope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(msg)
                }
              }

              when (tab) {
                ToolTab.CALCULATOR -> CalculatorScreen(
                  state = calculatorState,
                  hapticsEnabled = preferences.hapticFeedback,
                  onInput = viewModel::onCalculatorInput,
                  onToggleSign = viewModel::onCalculatorToggleSign,
                  onBackspace = viewModel::onCalculatorBackspace,
                  onClear = viewModel::onCalculatorClear,
                  onEquals = viewModel::onCalculatorEquals,
                  onUseHistory = viewModel::onUseHistoryItem,
                  onClearHistory = viewModel::onClearHistory,
                  onShowMessage = showMessage,
                )
                ToolTab.CONVERTER -> ConverterScreen(
                  state = converterState,
                  hapticsEnabled = preferences.hapticFeedback,
                  onSelectCategory = viewModel::onSelectCategory,
                  onSelectFromUnit = viewModel::onSelectFromUnit,
                  onSelectToUnit = viewModel::onSelectToUnit,
                  onSwapUnits = viewModel::onSwapUnits,
                  onInputChanged = viewModel::onConverterInputChanged,
                  onShowMessage = showMessage,
                )
                ToolTab.SPLITTER -> SplitterScreen(
                  state = splitterState,
                  hapticsEnabled = preferences.hapticFeedback,
                  onBillChanged = viewModel::onBillChanged,
                  onTipPercentChanged = viewModel::onTipPercentChanged,
                  onPeopleCountChanged = viewModel::onPeopleCountChanged,
                  onRoundUpToggled = viewModel::onRoundUpToggled,
                )
                ToolTab.TIMER -> TimerScreen(
                  state = timerState,
                  hapticsEnabled = preferences.hapticFeedback,
                  onModeChanged = viewModel::onTimerModeChanged,
                  onToggleStopwatch = viewModel::onToggleStopwatch,
                  onStopwatchLap = viewModel::onStopwatchLap,
                  onResetStopwatch = viewModel::onResetStopwatch,
                  onSetCountdownPreset = viewModel::onSetCountdownPreset,
                  onAdjustCountdownMinutes = viewModel::onAdjustCountdownMinutes,
                  onToggleCountdown = viewModel::onToggleCountdown,
                  onResetCountdown = viewModel::onResetCountdown,
                )
              }
            }
          }
        }
      }

      if (showSettings) {
        SettingsDialog(
          preferences = preferences,
          onThemeModeChange = viewModel::setThemeMode,
          onHapticChange = viewModel::setHapticFeedback,
          onPrecisionChange = viewModel::setDecimalPrecision,
          onDismiss = { showSettings = false },
        )
      }
    }
  }
}
