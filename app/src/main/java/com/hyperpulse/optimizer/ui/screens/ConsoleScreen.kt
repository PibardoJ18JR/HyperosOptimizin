package com.hyperpulse.optimizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hyperpulse.optimizer.ui.components.LiquidGlassCard
import com.hyperpulse.optimizer.ui.theme.TextPrimary
import com.hyperpulse.optimizer.ui.theme.TextSecondary
import com.hyperpulse.optimizer.viewmodel.MainViewModel

/**
 * Consola de comandos root sin depender de Termux: el texto se ejecuta
 * directamente vía la sesión libsu ya abierta en RootManager.
 */
@Composable
fun ConsoleScreen(viewModel: MainViewModel) {
    var command by remember { mutableStateOf("") }
    val output by viewModel.consoleOutput.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Consola de comandos", color = TextPrimary, fontSize = 20.sp)

        OutlinedTextField(
            value = command,
            onValueChange = { command = it },
            label = { Text("Comando (se ejecuta como root)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default
        )

        Button(
            onClick = { if (command.isNotBlank()) viewModel.runCustomCommand(command) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ejecutar")
        }

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Text(
                text = output.ifBlank { "La salida aparecerá acá." },
                color = TextSecondary,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}

// Nota: la función de "guardar preset con nombre e ícono" (persistencia de
// comandos favoritos) se deja como TODO — requiere una capa simple de
// almacenamiento local (DataStore o un archivo JSON) que no se incluyó
// en este primer esqueleto para mantenerlo compilable y revisable.
