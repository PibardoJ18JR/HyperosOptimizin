package com.hyperpulse.optimizer.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyperpulse.optimizer.ui.theme.NeonCyan
import com.hyperpulse.optimizer.ui.theme.TextPrimary
import com.hyperpulse.optimizer.ui.theme.TextSecondary
import com.hyperpulse.optimizer.viewmodel.OptimizationProgress

/**
 * Overlay de pantalla completa: el contenido de atrás se desenfoca
 * (el llamador aplica `.liquidBlur()` al contenido principal) y esta
 * tarjeta flota encima con el estado del proceso en curso.
 */
@Composable
fun GhostProgressOverlay(
    progress: OptimizationProgress,
    onDismiss: () -> Unit
) {
    val animatedPercent by animateFloatAsState(
        targetValue = progress.percent.toFloat(),
        animationSpec = tween(durationMillis = 400),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)), // scrim: refuerza el blur en API < 31
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(modifier = Modifier.padding(32.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${animatedPercent.toInt()}%",
                    color = NeonCyan,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = progress.statusText,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                progress.resultText?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(text = it, color = TextSecondary, fontSize = 14.sp)
                }
                if (!progress.running) {
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onDismiss) { Text("Cerrar") }
                }
            }
        }
    }
}
