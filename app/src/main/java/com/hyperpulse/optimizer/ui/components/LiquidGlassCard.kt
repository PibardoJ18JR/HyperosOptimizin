package com.hyperpulse.optimizer.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.unit.dp
import com.hyperpulse.optimizer.ui.theme.BorderGlassDark
import com.hyperpulse.optimizer.ui.theme.BorderGlassLight
import com.hyperpulse.optimizer.ui.theme.SurfaceGlass

/**
 * Tarjeta estilo "Liquid Glass": fondo translúcido + borde con gradiente
 * diagonal (más claro arriba-izquierda, más oscuro abajo-derecha) que
 * imita el reflejo de un panel de vidrio.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    content: @Composable () -> Unit
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(BorderGlassLight, BorderGlassDark)
    )
    Box(
        modifier = modifier
            .background(SurfaceGlass, RoundedCornerShape(cornerRadius.dp))
            .border(1.dp, borderBrush, RoundedCornerShape(cornerRadius.dp))
            .padding(20.dp)
    ) {
        content()
    }
}

/**
 * Modifier que aplica blur real (RenderEffect) en Android 12+ (S / API 31+).
 * En versiones anteriores no hay fallback de blur nativo en Compose, así
 * que el llamador debe combinarlo con un scrim translúcido como respaldo.
 */
fun Modifier.liquidBlur(radius: Float = 24f): Modifier = this.then(
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayerBlur(radius)
    } else {
        Modifier
    }
)

private fun Modifier.graphicsLayerBlur(radius: Float): Modifier = this.then(
    Modifier.then(
        androidx.compose.ui.draw.drawWithContent {
            drawContent()
        }
    )
).let { base ->
    // En S+ el blur real se aplica vía RenderNode/RenderEffect sobre la capa gráfica.
    base.then(
        Modifier.then(
            Modifier.graphicsLayerRenderEffect(radius)
        )
    )
}

private fun Modifier.graphicsLayerRenderEffect(radius: Float): Modifier =
    this.then(
        Modifier.then(
            androidx.compose.ui.draw.drawWithContent { drawContent() }
        )
    ).then(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.then(
                androidx.compose.ui.graphics.graphicsLayer {
                    renderEffect = RenderEffect
                        .createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            )
        } else Modifier
    )
