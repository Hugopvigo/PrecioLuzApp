package com.precioluz.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import com.precioluz.app.ui.theme.AuroraBlueDark
import com.precioluz.app.ui.theme.AuroraBlueLight
import com.precioluz.app.ui.theme.AuroraGreenLight
import com.precioluz.app.ui.theme.AuroraPinkDark
import com.precioluz.app.ui.theme.AuroraPinkLight
import com.precioluz.app.ui.theme.AuroraPurpleDark
import com.precioluz.app.ui.theme.AuroraTealDark
import com.precioluz.app.ui.theme.AuroraYellowLight
import com.precioluz.app.ui.theme.BgDark
import com.precioluz.app.ui.theme.BgLight
import com.precioluz.app.ui.theme.PrecioLuzTheme
import kotlin.math.cos
import kotlin.math.sin

// Aurora muy suave: cachea los gradientes con drawWithCache para evitar alocaciones por frame
// y respeta la configuración del sistema de reducir animaciones.
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
) {
    val isDark = PrecioLuzTheme.colors.isDark
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }

    val phase = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "aurora")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "aurora_phase",
        )
        animated
    } else {
        0f
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val baseColor = if (isDark) BgDark else BgLight
                val cachedBlobs = if (isDark) {
                    listOf(
                        CachedBlob(Offset(w * 0.14f, h * 0.10f), w * 0.62f, AuroraPurpleDark.copy(alpha = 0.26f)),
                        CachedBlob(Offset(w * 0.88f, h * 0.06f), w * 0.65f, AuroraBlueDark.copy(alpha = 0.24f)),
                        CachedBlob(Offset(w * 0.86f, h * 0.84f), w * 0.75f, AuroraTealDark.copy(alpha = 0.20f)),
                        CachedBlob(Offset(w * 0.06f, h * 0.90f), w * 0.70f, AuroraPinkDark.copy(alpha = 0.18f)),
                    )
                } else {
                    listOf(
                        CachedBlob(Offset(w * 0.16f, h * 0.12f), w * 0.60f, AuroraPinkLight.copy(alpha = 0.32f)),
                        CachedBlob(Offset(w * 0.86f, h * 0.08f), w * 0.65f, AuroraBlueLight.copy(alpha = 0.34f)),
                        CachedBlob(Offset(w * 0.84f, h * 0.82f), w * 0.70f, AuroraGreenLight.copy(alpha = 0.30f)),
                        CachedBlob(Offset(w * 0.08f, h * 0.86f), w * 0.68f, AuroraYellowLight.copy(alpha = 0.28f)),
                    )
                }

                onDrawBehind {
                    drawRect(color = baseColor)
                    val dx = sin(phase) * w * 0.02f
                    val dy = cos(phase) * h * 0.02f
                    withTransform({ translate(dx, dy) }) {
                        cachedBlobs.forEach { blob ->
                            drawCircle(
                                brush = blob.brush,
                                radius = blob.radius,
                                center = blob.center,
                            )
                        }
                    }
                }
            },
    )
}

private class CachedBlob(
    val center: Offset,
    val radius: Float,
    color: Color,
) {
    val brush: Brush = Brush.radialGradient(
        colors = listOf(color, Color.Transparent),
        center = center,
        radius = radius.coerceAtLeast(1f),
    )
}
