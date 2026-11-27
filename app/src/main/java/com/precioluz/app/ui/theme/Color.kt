package com.precioluz.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.precioluz.app.domain.model.PriceTier
import com.precioluz.app.domain.model.Tramo

// Tokens alineados con los de precioluz.hugoperezvigo.es (web/src/index.css).
val BgLight          = Color(0xFFE9EEF7)
val BgDark           = Color(0xFF0A0E16)
val GlassBgLight     = Color(0xFFFFFFFF)
val GlassBgDark      = Color(0xFF151C29)
val GlassBorderLight = Color(0xFFC9D2E1)
val GlassBorderDark  = Color(0xFF2D384D)
val InkLight         = Color(0xFF0E1420)
val InkDark          = Color(0xFFF1F4FA)
val MutedLight       = Color(0xFF4B5870)
val MutedDark        = Color(0xFFA3AFC4)

// ── Aurora (muy suave: la opacidad se aplica al dibujar) ────────
val AuroraPinkLight   = Color(0xFFFFB3D1)
val AuroraBlueLight   = Color(0xFFB4D2FF)
val AuroraGreenLight  = Color(0xFFB2FFE4)
val AuroraYellowLight = Color(0xFFFFECB0)
val AuroraPurpleDark  = Color(0xFF7C3AFF)
val AuroraBlueDark    = Color(0xFF1E6BFF)
val AuroraTealDark    = Color(0xFF00D3A4)
val AuroraPinkDark    = Color(0xFFFF2D84)

// ── Marca ───────────────────────────────────────────────────────
val BrandOrangeStart = Color(0xFFFFC24D)
val BrandOrangeEnd   = Color(0xFFFF7A00)
val LiveGreen        = Color(0xFF30D158)

@Immutable
data class PrecioLuzColors(
    val isDark: Boolean,
    val background: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val controlBg: Color,
    val pillActiveBg: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val nowHighlight: Color,
    val switchThumb: Color,
    val switchTrack: Color,
    val tramoValle: Color,
    val tramoLlano: Color,
    val tramoPunta: Color,
    val tierGreen: Color,
    val tierYellow: Color,
    val tierOrange: Color,
    val tierRed: Color,
) {
    fun tramoColor(tramo: Tramo): Color = when (tramo) {
        Tramo.VALLE -> tramoValle
        Tramo.LLANO -> tramoLlano
        Tramo.PUNTA -> tramoPunta
    }

    fun tierColor(tier: PriceTier): Color = when (tier) {
        PriceTier.GREEN -> tierGreen
        PriceTier.YELLOW -> tierYellow
        PriceTier.ORANGE -> tierOrange
        PriceTier.RED -> tierRed
    }
}

val LightPrecioLuzColors = PrecioLuzColors(
    isDark = false,
    background = BgLight,
    cardBg = GlassBgLight,
    cardBorder = GlassBorderLight,
    controlBg = Color(0xFFF7F9FC),
    pillActiveBg = Color(0xFFFFFFFF),
    textPrimary = InkLight,
    textMuted = MutedLight,
    nowHighlight = Color(0xFFFFDDAA),
    switchThumb = Color(0xFFFFFFFF),
    switchTrack = Color(0xFF05994A),
    tramoValle = Color(0xFF05994A),
    tramoLlano = Color(0xFFD98600),
    tramoPunta = Color(0xFFD91F2B),
    tierGreen = Color(0xFF15A34A),
    tierYellow = Color(0xFFB89500),
    tierOrange = Color(0xFFD95200),
    tierRed = Color(0xFFCC1624),
)

val DarkPrecioLuzColors = PrecioLuzColors(
    isDark = true,
    background = BgDark,
    cardBg = GlassBgDark,
    cardBorder = GlassBorderDark,
    controlBg = Color(0xFF151C29),
    pillActiveBg = Color(0xFF2A3446),
    textPrimary = InkDark,
    textMuted = MutedDark,
    nowHighlight = Color(0xFF4A3108),
    switchThumb = Color(0xFF0E1420),
    switchTrack = Color(0xFF05994A),
    tramoValle = Color(0xFF1FE27F),
    tramoLlano = Color(0xFFFFB81F),
    tramoPunta = Color(0xFFFF4D5A),
    tierGreen = Color(0xFF30D158),
    tierYellow = Color(0xFFFFE433),
    tierOrange = Color(0xFFFF7020),
    tierRed = Color(0xFFFF3B30),
)
