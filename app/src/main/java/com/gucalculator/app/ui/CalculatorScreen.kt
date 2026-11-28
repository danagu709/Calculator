package com.gucalculator.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gucalculator.app.CalculatorAction
import com.gucalculator.app.CalculatorViewModel

private val Bg = Color(0xFF030711)
private val Panel = Color(0xFF081120)
private val Key = Color(0xFF0B1527)
private val Blue = Color(0xFF1976FF)
private val TextPrimary = Color(0xFFE9F2FF)
private val TextSecondary = Color(0xFF8CA8CC)

@Composable
fun CalculatorScreen(vm: CalculatorViewModel) {
    val state by vm.ui.collectAsState()

    Surface(color = Bg, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Header()
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1.7f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Display(state.expression, state.result)
                    ModeBar(state.degrees) { vm.onAction(CalculatorAction.ToggleAngle) }
                    Keypad { vm.onAction(it) }
                }
                HistoryPanel(
                    history = state.history,
                    modifier = Modifier.weight(0.8f),
                    onRestore = { vm.onAction(CalculatorAction.Restore(it)) },
                    onClear = { vm.onAction(CalculatorAction.ClearHistory) }
                )
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    Brush.linearGradient(listOf(Blue, Color(0xFF64B5FF))),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("G", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Text("gucalculator", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.Settings, null, tint = TextSecondary)
    }
}

@Composable
private fun Display(expression: String, result: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF050A13), Color(0xFF02050A))),
                RoundedCornerShape(20.dp)
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            expression.ifBlank { "Введите выражение" },
            color = TextSecondary,
            fontSize = 22.sp,
            textAlign = TextAlign.End
        )
        Spacer(Modifier.height(18.dp))
        Text(
            result,
            color = TextPrimary,
            fontSize = 48.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ModeBar(degrees: Boolean, toggleAngle: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ModeChip("Обычный", true)
        ModeChip("Инженерный", false)
        ModeChip("График", false)
        ModeChip("Конвертер", false)
        Spacer(Modifier.weight(1f))
        FilterChip(
            selected = degrees,
            onClick = toggleAngle,
            label = { Text(if (degrees) "DEG" else "RAD") },
            leadingIcon = { Icon(Icons.Default.SwapHoriz, null) }
        )
    }
}

@Composable
private fun ModeChip(text: String, selected: Boolean) {
    Surface(
        color = if (selected) Color(0xFF0C3A8E) else Panel,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(text, color = if (selected) Color.White else TextSecondary)
        }
    }
}

@Composable
private fun Keypad(onAction: (CalculatorAction) -> Unit) {
    val rows = listOf(
        listOf("sin", "cos", "tan", "log", "ln", "π"),
        listOf("√", "∛", "^", "!", "e", "%"),
        listOf("(", ")", "7", "8", "9", "÷"),
        listOf("4", "5", "6", "×", "−", "⌫"),
        listOf("1", "2", "3", "+", "C", "="),
        listOf("0", ".", "±")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    val action = when (label) {
                        "C" -> CalculatorAction.Clear
                        "⌫" -> CalculatorAction.Backspace
                        "=" -> CalculatorAction.Equals
                        "√" -> CalculatorAction.Input("sqrt(")
                        "∛" -> CalculatorAction.Input("cbrt(")
                        "÷" -> CalculatorAction.Input("/")
                        "×" -> CalculatorAction.Input("*")
                        "−" -> CalculatorAction.Input("-")
                        "±" -> CalculatorAction.Input("-")
                        "!" -> CalculatorAction.Input("!")
                        else -> CalculatorAction.Input(label)
                    }
                    KeyButton(label, action, onAction, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    action: CalculatorAction,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier
) {
    val primary = label == "=" || label == "+"
    Button(
        onClick = { onAction(action) },
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Blue else Key,
            contentColor = TextPrimary
        )
    ) {
        Text(label, fontSize = 20.sp)
    }
}

@Composable
private fun HistoryPanel(
    history: List<com.gucalculator.app.HistoryItem>,
    modifier: Modifier,
    onRestore: (com.gucalculator.app.HistoryItem) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(Panel, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, null, tint = Blue)
            Spacer(Modifier.width(8.dp))
            Text("История", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onClear) {
                Icon(Icons.Default.Delete, "Очистить", tint = TextSecondary)
            }
        }

        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Пока нет вычислений", color = TextSecondary)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history) { item ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onRestore(item) }
                            .padding(8.dp)
                    ) {
                        Text(item.expression, color = TextSecondary, fontSize = 15.sp)
                        Text(item.result, color = TextPrimary, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}
