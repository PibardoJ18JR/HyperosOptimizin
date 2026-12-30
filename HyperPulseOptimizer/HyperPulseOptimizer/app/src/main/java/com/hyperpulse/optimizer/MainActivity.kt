package com.hyperpulse.optimizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.hyperpulse.optimizer.ui.screens.ConsoleScreen
import com.hyperpulse.optimizer.ui.screens.HomeScreen
import com.hyperpulse.optimizer.ui.theme.HyperPulseTheme
import com.hyperpulse.optimizer.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HyperPulseTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(viewModel)
                }
            }
        }
    }
}

@Composable
private fun AppRoot(viewModel: MainViewModel) {
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.Terminal, contentDescription = "Consola") },
                    label = { Text("Consola") }
                )
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(viewModel)
                1 -> ConsoleScreen(viewModel)
            }
        }
        // padding de Scaffold deliberadamente no aplicado dentro de cada
        // pantalla individual para simplificar el ejemplo: en producción,
        // envolver cada Screen en Modifier.padding(padding).
    }
}
