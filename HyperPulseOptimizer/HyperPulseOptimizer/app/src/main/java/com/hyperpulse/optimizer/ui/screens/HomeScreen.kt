package com.hyperpulse.optimizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hyperpulse.optimizer.optimization.OptimizationPresets
import com.hyperpulse.optimizer.root.RootManagerType
import com.hyperpulse.optimizer.root.SocVendor
import com.hyperpulse.optimizer.ui.components.GhostProgressOverlay
import com.hyperpulse.optimizer.ui.components.LiquidGlassCard
import com.hyperpulse.optimizer.ui.components.liquidBlur
import com.hyperpulse.optimizer.ui.theme.*
import com.hyperpulse.optimizer.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val rootStatus by viewModel.rootStatus.collectAsStateWithLifecycle()
    val deviceInfo by viewModel.deviceInfo.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .liquidBlur(if (progress.running || progress.percent == 100) 18f else 0f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "HyperPulse Optimizer",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item { RootStatusCard(rootStatus) }

            deviceInfo?.let { info ->
                item { HardwareCard(info) }
            }

            item {
                Text("Optimización rápida", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }

            item {
                PresetButton("Modo Día a Día") {
                    val soc = deviceInfo?.socVendor ?: SocVendor.UNKNOWN
                    viewModel.runPreset(OptimizationPresets.dailyMode(soc))
                }
            }
            item {
                PresetButton("Modo Juegos Ultra") {
                    val soc = deviceInfo?.socVendor ?: SocVendor.UNKNOWN
                    // Lista de paquetes de juegos instalados — reemplazar por detección real.
                    viewModel.runPreset(OptimizationPresets.gamingMode(soc, emptyList()))
                }
            }
            item {
                PresetButton("Limpieza Rápida de RAM") {
                    viewModel.runPreset(OptimizationPresets.quickRamClean())
                }
            }
        }

        if (progress.running || progress.percent == 100) {
            GhostProgressOverlay(progress = progress, onDismiss = { viewModel.dismissProgress() })
        }
    }
}

@Composable
private fun RootStatusCard(status: com.hyperpulse.optimizer.root.RootStatus?) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when {
                status == null -> Text("Verificando root...", color = TextSecondary)
                status.hasRoot -> {
                    Text("✓", color = SuccessGreen, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Acceso Root concedido", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Gestor: ${status.manager.label()}${status.version?.let { " ($it)" } ?: ""}",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
                else -> {
                    Text("✕", color = DangerRed, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Sin acceso Root", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Guía: desbloqueo de bootloader + Magisk/KernelSU",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareCard(info: com.hyperpulse.optimizer.root.DeviceInfo) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(info.model, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            InfoLine("SoC", "${info.platform} (${info.socVendor.name})")
            InfoLine("Kernel", info.kernelVersion)
            InfoLine("Parche de seguridad", info.securityPatch)
            InfoLine("RAM libre", "${info.freeRamMb} MB / ${info.totalRamMb} MB")
            info.batteryTempC?.let { InfoLine("Temperatura batería", "%.1f°C".format(it)) }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Text(value, color = TextPrimary, fontSize = 13.sp)
    }
}

@Composable
private fun PresetButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = NeonBlue.copy(alpha = 0.25f),
            contentColor = TextPrimary
        )
    ) {
        Text(label)
    }
}

private fun RootManagerType.label(): String = when (this) {
    RootManagerType.MAGISK -> "Magisk"
    RootManagerType.KERNELSU -> "KernelSU"
    RootManagerType.APATCH -> "APatch"
    RootManagerType.UNKNOWN_ROOT -> "Root (gestor no identificado)"
    RootManagerType.NONE -> "Ninguno"
}
