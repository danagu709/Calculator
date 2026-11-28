package com.gucalculator.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.gucalculator.app.HistoryItem

private val Bg = Color(0xFF020611)
private val Panel = Color(0xFF081120)
private val Key = Color(0xFF0B1730)
private val Blue = Color(0xFF1677FF)
private val TextPrimary = Color(0xFFF5F8FF)
private val TextSecondary = Color(0xFF9BB1D0)

@Composable
fun CalculatorScreen(vm: CalculatorViewModel) {
    val state by vm.ui.collectAsState()
    var showHistory by remember { mutableStateOf(false) }

    Surface(color = Bg, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val compact = maxWidth < 600.dp

            if (compact) {
                Column(
                    Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Header(onHistory = { showHistory = !showHistory })
                    Display(state.expression, state.result)
                    ModeBar(state.degrees) { vm.onAction(CalculatorAction.ToggleAngle) }
                    Keypad { vm.onAction(it) }

                    if (showHistory) {
                        HistoryPanel(
                            history = state.history,
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            onRestore = { vm.onAction(CalculatorAction.Restore(it)); showHistory = false },
                            onClear = { vm.onAction(CalculatorAction.ClearHistory) }
                        )
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Header(onHistory = {})
                        Display(state.expression, state.result)
                        ModeBar(state.degrees) { vm.onAction(CalculatorAction.ToggleAngle) }
                        Keypad { vm.onAction(it) }
                    }
                    HistoryPanel(
                        state.history,
                        Modifier.width(270.dp).fillMaxHeight(),
                        { vm.onAction(CalculatorAction.Restore(it)) },
                        { vm.onAction(CalculatorAction.ClearHistory) }
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(onHistory: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The launcher icon is also shown in-app for a consistent brand.
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0A1426)
        ) {
            Text("G", Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                color = Color(0xFF2D8CFF), fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text("gucalculator", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onHistory) {
            Icon(Icons.Default.History, "История", tint = Blue)
        }
        Icon(Icons.Default.Settings, "Настройки", tint = TextSecondary, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun Display(expression: String, result: String) {
    Column(
        Modifier.fillMaxWidth()
            .heightIn(min = 145.dp, max = 185.dp)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF060C17), Color(0xFF02050A))),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            expression.ifBlank { "Введите выражение" },
            color = TextSecondary,
            fontSize = 20.sp,
            textAlign = TextAlign.End,
            maxLines = 3,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
        Text(
            result,
            color = TextPrimary,
            fontSize = 42.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1
        )
    }
}

@Composable
private fun ModeBar(degrees: Boolean, toggleAngle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        ModeChip("Обычный", true)
        ModeChip("Инженерный", false)
        ModeChip("График", false)
        ModeChip("Конвертер", false)
        FilterChip(
            selected = degrees,
            onClick = toggleAngle,
            label = { Text(if (degrees) "DEG" else "RAD") }
        )
    }
}

@Composable
private fun ModeChip(text: String, selected: Boolean) {
    Surface(
        color = if (selected) Color(0xFF0D4BAF) else Panel,
        shape = RoundedCornerShape(11.dp),
        modifier = Modifier.height(40.dp)
    ) {
        Box(Modifier.padding(horizontal = 13.dp), contentAlignment = Alignment.Center) {
            Text(text, color = TextPrimary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun Keypad(onAction: (CalculatorAction) -> Unit) {
    val rows = listOf(
        listOf("sin", "cos", "tan", "log", "ln", "π"),
        listOf("√", "∛", "^", "!", "%", "e"),
        listOf("(", ")", "7", "8", "9", "÷"),
        listOf("4", "5", "6", "×", "−", "⌫"),
        listOf("1", "2", "3", "+", "C", "="),
        listOf("0", ".", "±")
    )

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        rows.forEach { row ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                row.forEach { label ->
                    val action = when (label) {
                        "C" -> CalculatorAction.Clear
                        "⌫" -> CalculatorAction.Backspace
                        "=" -> CalculatorAction.Equals
                        "√" -> CalculatorAction.Input("sqrt")
                        "∛" -> CalculatorAction.Input("cbrt")
                        "sin", "cos", "tan", "log", "ln" -> CalculatorAction.Input(label)
                        "÷" -> CalculatorAction.Input("/")
                        "×" -> CalculatorAction.Input("*")
                        "−" -> CalculatorAction.Input("-")
                        "±" -> CalculatorAction.Input("-")
                        else -> CalculatorAction.Input(label)
                    }
                    KeyButton(label, action, onAction, Modifier.weight(1f))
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
    val accent = label == "="
    val clear = label == "C"
    Button(
        onClick = { onAction(action) },
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(13.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                accent -> Blue
                clear -> Color(0xFF17253D)
                else -> Key
            },
            contentColor = TextPrimary
        )
    ) {
        if (label == "⌫") {
            Icon(
                Icons.Default.Backspace,
                contentDescription = "Удалить",
                tint = TextPrimary,
                modifier = Modifier.size(21.dp)
            )
        } else {
            Text(
                label,
                color = TextPrimary,
                fontSize = if (label.length > 2) 16.sp else 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HistoryPanel(
    history: List<HistoryItem>,
    modifier: Modifier,
    onRestore: (HistoryItem) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier.background(Panel, RoundedCornerShape(17.dp)).padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, null, tint = Blue)
            Spacer(Modifier.width(6.dp))
            Text("История", color = TextPrimary, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onClear) {
                Icon(Icons.Default.Delete, "Очистить", tint = TextSecondary)
            }
        }
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Пока нет вычислений", color = TextSecondary, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(history) { item ->
                    Column(
                        Modifier.fillMaxWidth().clickable { onRestore(item) }.padding(7.dp)
                    ) {
                        Text(item.expression, color = TextSecondary, fontSize = 13.sp)
                        Text(item.result, color = TextPrimary, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}
