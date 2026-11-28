package com.gucalculator.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.roundToInt

data class HistoryItem(val expression: String, val result: String)
data class CalculatorUiState(val expression:String="", val result:String="0", val degrees:Boolean=true, val history:List<HistoryItem> = emptyList())
sealed interface CalculatorAction {
    data class Input(val value:String): CalculatorAction
    data object Clear: CalculatorAction
    data object Backspace: CalculatorAction
    data object Equals: CalculatorAction
    data object ToggleAngle: CalculatorAction
    data object ClearHistory: CalculatorAction
    data class Restore(val item:HistoryItem): CalculatorAction
}
class CalculatorViewModel(private val engine:CalculatorEngine=CalculatorEngine()):ViewModel(){
    private val _ui=MutableStateFlow(CalculatorUiState())
    val ui:StateFlow<CalculatorUiState> = _ui.asStateFlow()
    fun onAction(a:CalculatorAction){
        when(a){
            is CalculatorAction.Input->append(a.value)
            CalculatorAction.Clear->_ui.value=_ui.value.copy(expression="",result="0")
            CalculatorAction.Backspace->_ui.value=_ui.value.copy(expression=_ui.value.expression.dropLast(1),result="0")
            CalculatorAction.Equals->calculate()
            CalculatorAction.ToggleAngle->_ui.value=_ui.value.copy(degrees=!_ui.value.degrees)
            CalculatorAction.ClearHistory->_ui.value=_ui.value.copy(history=emptyList())
            is CalculatorAction.Restore->_ui.value=_ui.value.copy(expression=a.item.expression,result=a.item.result)
        }
    }
    private fun append(v:String){
        val x=when(v){"sin","cos","tan","log","ln","sqrt","cbrt"->"$v(";else->v}
        val e=_ui.value.expression
        if(x=="."&&e.takeLastWhile{it.isDigit()||it=='.'}.contains('.'))return
        _ui.value=_ui.value.copy(expression=e+x,result="0")
    }
    private fun calculate(){
        val raw=_ui.value.expression
        if(raw.isBlank())return
        val e=raw+")".repeat((raw.count{it=='('}-raw.count{it==')'}).coerceAtLeast(0))
        runCatching{engine.evaluate(e,_ui.value.degrees)}.onSuccess{
            val r=format(it)
            _ui.value=_ui.value.copy(expression=e,result=r,history=(listOf(HistoryItem(e,r))+_ui.value.history).take(30))
        }.onFailure{_ui.value=_ui.value.copy(result="Ошибка")}
    }
    private fun format(v:Double):String{
        if(!v.isFinite())return "Ошибка"
        return if(abs(v-v.roundToInt())<1e-10)v.roundToInt().toString()
        else "%.10f".format(v).trimEnd('0').trimEnd('.')
    }
}
