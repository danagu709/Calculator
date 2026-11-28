package com.gucalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gucalculator.app.ui.CalculatorScreen
import com.gucalculator.app.ui.theme.GucalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GucalculatorTheme {
                val vm: CalculatorViewModel = viewModel()
                CalculatorScreen(vm)
            }
        }
    }
}
