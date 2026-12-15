package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.domain.BillSplitResult
import com.example.domain.BillSplitterEngine
import com.example.domain.CalculationResult
import com.example.domain.CalculatorEngine
import com.example.domain.MeasureUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ToolTab {
  CALCULATOR,
  CONVERTER,
  SPLITTER,
  TIMER,
}

enum class TimerMode {
  STOPWATCH,
  COUNTDOWN,
}

data class HistoryItem(
  val id: Long,
  val expression: String,
  val result: String,
)

data class LapEntry(
  val index: Int,
  val lapMillis: Long,
  val totalMillis: Long,
)

data class CalculatorUiState(
  val expression: String = "",
  val livePreview: String = "0",
  val errorMessage: String? = null,
  val justEvaluated: Boolean = false,
  val history: List<HistoryItem> = emptyList(),
)

data class ConverterUiState(
  val category: UnitCategory = UnitCategory.LENGTH,
  val fromUnit: MeasureUnit = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)[2], // Meter
  val toUnit: MeasureUnit = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)[5], // Foot
  val inputText: String = "1",
  val convertedText: String = "3.2808",
)

data class SplitterUiState(
  val billText: String = "100",
  val tipPercent: Int = 15,
  val peopleCount: Int = 2,
  val roundUpPerPerson: Boolean = false,
  val result: BillSplitResult = BillSplitterEngine.calculate(100.0, 15, 2, false),
)

data class TimerUiState(
  val mode: TimerMode = TimerMode.STOPWATCH,
  val stopwatchMillis: Long = 0L,
  val isStopwatchRunning: Boolean = false,
  val laps: List<LapEntry> = emptyList(),
  val countdownTotalMillis: Long = 5 * 60 * 1000L,
  val countdownRemainingMillis: Long = 5 * 60 * 1000L,
  val isCountdownRunning: Boolean = false,
  val isCountdownFinished: Boolean = false,
)

class PocketKitViewModel(application: Application) : AndroidViewModel(application) {

  private val preferencesRepository = PreferencesRepository(application)

  val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferences(),
    )

  private val _currentTab = MutableStateFlow(ToolTab.CALCULATOR)
  val currentTab: StateFlow<ToolTab> = _currentTab.asStateFlow()

  private val _calculatorState = MutableStateFlow(CalculatorUiState())
  val calculatorState: StateFlow<CalculatorUiState> = _calculatorState.asStateFlow()

  private val _converterState = MutableStateFlow(ConverterUiState())
  val converterState: StateFlow<ConverterUiState> = _converterState.asStateFlow()

  private val _splitterState = MutableStateFlow(SplitterUiState())
  val splitterState: StateFlow<SplitterUiState> = _splitterState.asStateFlow()

  private val _timerState = MutableStateFlow(TimerUiState())
  val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

  private var stopwatchJob: Job? = null
  private var stopwatchStartEpoch = 0L
  private var stopwatchAccumulated = 0L
  private var lastLapTotalMillis = 0L

  private var countdownJob: Job? = null
  private var countdownEndEpoch = 0L

  init {
    viewModelScope.launch {
      preferences.collect { prefs ->
        recomputeCalculatorPreview(_calculatorState.value.expression, prefs.decimalPrecision)
        recomputeConverter(prefs.decimalPrecision)
      }
    }
  }

  fun selectTab(tab: ToolTab) {
    _currentTab.value = tab
  }

  // --- Preferences ---

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setHapticFeedback(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setHapticFeedback(enabled) }
  }

  fun setDecimalPrecision(precision: Int) {
    viewModelScope.launch { preferencesRepository.setDecimalPrecision(precision) }
  }

  // --- Calculator ---

  fun onCalculatorInput(token: String) {
    val current = _calculatorState.value
    val isOperator = token in listOf("+", "−", "×", "÷", "%")
    val nextExpression = when {
      current.justEvaluated && !isOperator && token != ")" -> token
      current.justEvaluated && isOperator -> current.livePreview + token
      else -> {
        val prev = current.expression
        if (isOperator && prev.isEmpty() && token != "−") {
          ""
        } else if (isOperator && prev.lastOrNull()?.toString() in listOf("+", "−", "×", "÷")) {
          if (token == "%") prev else prev.dropLast(1) + token
        } else {
          prev + token
        }
      }
    }
    updateCalculatorExpression(nextExpression, justEvaluated = false)
  }

  fun onCalculatorToggleSign() {
    val current = _calculatorState.value.expression
    if (current.isEmpty()) {
      updateCalculatorExpression("−", justEvaluated = false)
      return
    }
    val next = if (current.startsWith("−") && current.count { it in "+−×÷" } == 1) {
      current.drop(1)
    } else if (!current.any { it in "+−×÷" }) {
      "−$current"
    } else {
      current
    }
    updateCalculatorExpression(next, justEvaluated = false)
  }

  fun onCalculatorBackspace() {
    val current = _calculatorState.value
    if (current.expression.isEmpty()) return
    updateCalculatorExpression(current.expression.dropLast(1), justEvaluated = false)
  }

  fun onCalculatorClear() {
    _calculatorState.update {
      it.copy(
        expression = "",
        livePreview = "0",
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun onCalculatorEquals() {
    val current = _calculatorState.value
    if (current.expression.isBlank()) return
    val precision = preferences.value.decimalPrecision
    when (val res = CalculatorEngine.evaluate(current.expression, precision)) {
      is CalculationResult.Success -> {
        val entry = HistoryItem(
          id = System.nanoTime(),
          expression = current.expression,
          result = res.formatted,
        )
        _calculatorState.update { state ->
          state.copy(
            expression = res.formatted,
            livePreview = res.formatted,
            errorMessage = null,
            justEvaluated = true,
            history = (listOf(entry) + state.history).take(30),
          )
        }
      }
      is CalculationResult.Error -> {
        _calculatorState.update { it.copy(errorMessage = res.reason) }
      }
      CalculationResult.Empty -> Unit
    }
  }

  fun onUseHistoryItem(item: HistoryItem) {
    updateCalculatorExpression(item.result, justEvaluated = true)
  }

  fun onClearHistory() {
    _calculatorState.update { it.copy(history = emptyList()) }
  }

  private fun updateCalculatorExpression(expr: String, justEvaluated: Boolean) {
    _calculatorState.update {
      it.copy(expression = expr, justEvaluated = justEvaluated, errorMessage = null)
    }
    recomputeCalculatorPreview(expr, preferences.value.decimalPrecision)
  }

  private fun recomputeCalculatorPreview(expr: String, precision: Int) {
    if (expr.isBlank()) {
      _calculatorState.update { it.copy(livePreview = "0", errorMessage = null) }
      return
    }
    when (val res = CalculatorEngine.evaluate(expr, precision)) {
      is CalculationResult.Success -> {
        _calculatorState.update { it.copy(livePreview = res.formatted, errorMessage = null) }
      }
      is CalculationResult.Error -> {
        // Don't flash error while user is mid-expression ending with an operator
        val trailingOp = expr.lastOrNull()?.toString() in listOf("+", "−", "×", "÷", "(", ".")
        if (!trailingOp) {
          _calculatorState.update { it.copy(errorMessage = res.reason) }
        }
      }
      CalculationResult.Empty -> {
        _calculatorState.update { it.copy(livePreview = "0", errorMessage = null) }
      }
    }
  }

  // --- Converter ---

  fun onSelectCategory(category: UnitCategory) {
    val units = UnitConverterEngine.unitsFor(category)
    val from = units.first()
    val to = units.getOrElse(1) { units.first() }
    _converterState.update {
      it.copy(category = category, fromUnit = from, toUnit = to)
    }
    recomputeConverter(preferences.value.decimalPrecision)
  }

  fun onSelectFromUnit(unit: MeasureUnit) {
    _converterState.update { it.copy(fromUnit = unit) }
    recomputeConverter(preferences.value.decimalPrecision)
  }

  fun onSelectToUnit(unit: MeasureUnit) {
    _converterState.update { it.copy(toUnit = unit) }
    recomputeConverter(preferences.value.decimalPrecision)
  }

  fun onSwapUnits() {
    _converterState.update { state ->
      state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit)
    }
    recomputeConverter(preferences.value.decimalPrecision)
  }

  fun onConverterInputChanged(text: String) {
    val filtered = text.filter { it.isDigit() || it == '.' || it == '-' }
    _converterState.update { it.copy(inputText = filtered) }
    recomputeConverter(preferences.value.decimalPrecision)
  }

  private fun recomputeConverter(precision: Int) {
    val state = _converterState.value
    val inputValue = state.inputText.toDoubleOrNull()
    val formatted = if (inputValue == null) {
      "0"
    } else {
      val converted = UnitConverterEngine.convert(inputValue, state.fromUnit, state.toUnit)
      CalculatorEngine.formatNumber(converted, precision)
    }
    _converterState.update { it.copy(convertedText = formatted) }
  }

  // --- Bill Splitter ---

  fun onBillChanged(text: String) {
    val filtered = text.filter { it.isDigit() || it == '.' }
    val dotIndex = filtered.indexOf('.')
    val sanitized = if (dotIndex >= 0) {
      val before = filtered.substring(0, dotIndex + 1)
      val after = filtered.substring(dotIndex + 1).replace(".", "").take(2)
      before + after
    } else {
      filtered
    }
    _splitterState.update { state ->
      val bill = sanitized.toDoubleOrNull() ?: 0.0
      state.copy(
        billText = sanitized,
        result = BillSplitterEngine.calculate(
          bill,
          state.tipPercent,
          state.peopleCount,
          state.roundUpPerPerson,
        ),
      )
    }
  }

  fun onTipPercentChanged(tip: Int) {
    val clamped = tip.coerceIn(0, 50)
    _splitterState.update { state ->
      val bill = state.billText.toDoubleOrNull() ?: 0.0
      state.copy(
        tipPercent = clamped,
        result = BillSplitterEngine.calculate(
          bill,
          clamped,
          state.peopleCount,
          state.roundUpPerPerson,
        ),
      )
    }
  }

  fun onPeopleCountChanged(delta: Int) {
    _splitterState.update { state ->
      val nextPeople = (state.peopleCount + delta).coerceIn(1, 30)
      val bill = state.billText.toDoubleOrNull() ?: 0.0
      state.copy(
        peopleCount = nextPeople,
        result = BillSplitterEngine.calculate(
          bill,
          state.tipPercent,
          nextPeople,
          state.roundUpPerPerson,
        ),
      )
    }
  }

  fun onRoundUpToggled(roundUp: Boolean) {
    _splitterState.update { state ->
      val bill = state.billText.toDoubleOrNull() ?: 0.0
      state.copy(
        roundUpPerPerson = roundUp,
        result = BillSplitterEngine.calculate(
          bill,
          state.tipPercent,
          state.peopleCount,
          roundUp,
        ),
      )
    }
  }

  // --- Timer & Stopwatch ---

  fun onTimerModeChanged(mode: TimerMode) {
    _timerState.update { it.copy(mode = mode) }
  }

  fun onToggleStopwatch() {
    val current = _timerState.value
    if (current.isStopwatchRunning) {
      stopwatchJob?.cancel()
      stopwatchAccumulated = current.stopwatchMillis
      _timerState.update { it.copy(isStopwatchRunning = false) }
    } else {
      stopwatchStartEpoch = System.currentTimeMillis()
      _timerState.update { it.copy(isStopwatchRunning = true) }
      stopwatchJob = viewModelScope.launch {
        while (true) {
          val elapsed = stopwatchAccumulated + (System.currentTimeMillis() - stopwatchStartEpoch)
          _timerState.update { it.copy(stopwatchMillis = elapsed) }
          delay(32L)
        }
      }
    }
  }

  fun onStopwatchLap() {
    val total = _timerState.value.stopwatchMillis
    if (total == 0L) return
    val lapDuration = (total - lastLapTotalMillis).coerceAtLeast(0L)
    lastLapTotalMillis = total
    _timerState.update { state ->
      val entry = LapEntry(
        index = state.laps.size + 1,
        lapMillis = lapDuration,
        totalMillis = total,
      )
      state.copy(laps = listOf(entry) + state.laps)
    }
  }

  fun onResetStopwatch() {
    stopwatchJob?.cancel()
    stopwatchAccumulated = 0L
    lastLapTotalMillis = 0L
    _timerState.update {
      it.copy(
        stopwatchMillis = 0L,
        isStopwatchRunning = false,
        laps = emptyList(),
      )
    }
  }

  fun onSetCountdownPreset(minutes: Int) {
    countdownJob?.cancel()
    val millis = minutes.coerceIn(1, 180) * 60_000L
    _timerState.update {
      it.copy(
        countdownTotalMillis = millis,
        countdownRemainingMillis = millis,
        isCountdownRunning = false,
        isCountdownFinished = false,
      )
    }
  }

  fun onAdjustCountdownMinutes(deltaMinutes: Int) {
    if (_timerState.value.isCountdownRunning) return
    val currentMinutes = (_timerState.value.countdownTotalMillis / 60_000L).toInt()
    val nextMinutes = (currentMinutes + deltaMinutes).coerceIn(1, 180)
    onSetCountdownPreset(nextMinutes)
  }

  fun onToggleCountdown() {
    val current = _timerState.value
    if (current.isCountdownRunning) {
      countdownJob?.cancel()
      _timerState.update { it.copy(isCountdownRunning = false) }
    } else {
      val startingRemaining = if (current.countdownRemainingMillis <= 0L) {
        current.countdownTotalMillis
      } else {
        current.countdownRemainingMillis
      }
      countdownEndEpoch = System.currentTimeMillis() + startingRemaining
      _timerState.update {
        it.copy(
          countdownRemainingMillis = startingRemaining,
          isCountdownRunning = true,
          isCountdownFinished = false,
        )
      }
      countdownJob = viewModelScope.launch {
        while (true) {
          val remaining = (countdownEndEpoch - System.currentTimeMillis()).coerceAtLeast(0L)
          if (remaining == 0L) {
            _timerState.update {
              it.copy(
                countdownRemainingMillis = 0L,
                isCountdownRunning = false,
                isCountdownFinished = true,
              )
            }
            break
          } else {
            _timerState.update { it.copy(countdownRemainingMillis = remaining) }
          }
          delay(50L)
        }
      }
    }
  }

  fun onResetCountdown() {
    countdownJob?.cancel()
    _timerState.update {
      it.copy(
        countdownRemainingMillis = it.countdownTotalMillis,
        isCountdownRunning = false,
        isCountdownFinished = false,
      )
    }
  }
}
