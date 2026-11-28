package com.gucalculator.app

import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HistoryItem(val expression: String, val result: String)

data class CalculatorUiState(
    val expression: String = "",
    val result: String = "0",
    val degrees: Boolean = true,
    val history: List<HistoryItem> = emptyList()
)

sealed interface CalculatorAction {
    data class Input(val value: String) : CalculatorAction
    data object Clear : CalculatorAction
    data object Backspace : CalculatorAction
    data object Equals : CalculatorAction
    data object ToggleAngle : CalculatorAction
    data object ClearHistory : CalculatorAction
    data class Restore(val item: HistoryItem) : CalculatorAction
}

class CalculatorViewModel(
    private val engine: CalculatorEngine = CalculatorEngine()
) : ViewModel() {
    private val _ui = MutableStateFlow(CalculatorUiState())
    val ui: StateFlow<CalculatorUiState> = _ui.asStateFlow()

    fun onAction(action: CalculatorAction) {
        val state = _ui.value
        when (action) {
            is CalculatorAction.Input ->
                _ui.value = state.copy(expression = state.expression + action.value)

            CalculatorAction.Clear ->
                _ui.value = state.copy(expression = "", result = "0")

            CalculatorAction.Backspace ->
                _ui.value = state.copy(expression = state.expression.dropLast(1))

            CalculatorAction.ToggleAngle ->
                _ui.value = state.copy(degrees = !state.degrees)

            CalculatorAction.ClearHistory ->
                _ui.value = state.copy(history = emptyList())

            is CalculatorAction.Restore ->
                _ui.value = state.copy(
                    expression = action.item.expression,
                    result = action.item.result
                )

            CalculatorAction.Equals -> calculate()
        }
    }

    private fun calculate() {
        val state = _ui.value
        if (state.expression.isBlank()) return

        runCatching {
            val value = engine.evaluate(state.expression, state.degrees)
            format(value)
        }.onSuccess { result ->
            _ui.value = state.copy(
                result = result,
                history = (listOf(HistoryItem(state.expression, result)) + state.history)
                    .take(30)
            )
        }.onFailure {
            _ui.value = state.copy(result = "Ошибка")
        }
    }

    private fun format(value: Double): String {
        if (!value.isFinite()) return "Ошибка"
        return if (abs(value - value.roundToInt()) < 1e-10) {
            value.roundToInt().toString()
        } else {
            "%.10f".format(value).trimEnd('0').trimEnd('.')
        }
    }
}
