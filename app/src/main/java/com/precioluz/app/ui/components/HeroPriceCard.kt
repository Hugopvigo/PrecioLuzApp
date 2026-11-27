package com.precioluz.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.PriceTier
import com.precioluz.app.domain.model.Tramo
import com.precioluz.app.domain.model.formatHour
import com.precioluz.app.domain.model.formatPrice
import com.precioluz.app.domain.model.versusAverage
import com.precioluz.app.ui.theme.PrecioLuzTheme

@Composable
fun HeroPriceCard(
    day: DayPrices,
    currentHour: Int,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    val safeHour = currentHour.coerceIn(0, day.hours.lastIndex)
    val hourData = if (isToday) day.hours[safeHour] else null
    val price = hourData?.price ?: day.avg
    val tier = hourData?.tier ?: day.hours[day.min.hour].tier
    val tierColor = colors.tierColor(tier)

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(tierColor.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.9f, 0f),
                        radius = (size.width * 0.9f).coerceAtLeast(1f),
                    )
                    onDrawBehind {
                        drawRect(brush = haloBrush)
                    }
                }
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Text(
                text = if (isToday) {
                    "Ahora · ${formatHour(safeHour)}–${formatHour(safeHour + 1)} h · ${hourData?.tramo?.label().orEmpty()}"
                } else {
                    "Precio medio · mañana"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
            )

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatPrice(price),
                    style = MaterialTheme.typography.displayLarge,
                    color = tierColor,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "€/kWh",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
                    modifier = Modifier.padding(bottom = 7.dp),
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isToday) {
                    versusAverage(price, day.avg)
                } else {
                    "Mín ${formatPrice(day.min.price)} · Máx ${formatPrice(day.max.price)}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
            )

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriceTierChip(tier = tier, estimated = !isToday)
                hourData?.let { TramoChip(tramo = it.tramo) }
            }
            if (isToday && hourData != null) {
                Spacer(Modifier.height(8.dp))
                TrendChip(day = day, currentHour = safeHour)
            }
        }
    }
}

@Composable
fun PriceTierChip(tier: PriceTier, estimated: Boolean = false) {
    val color = PrecioLuzTheme.colors.tierColor(tier)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(
            text = if (estimated) "estimado" else tier.label(),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = color,
        )
    }
}

@Composable
fun TramoChip(tramo: Tramo) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Text(
        text = tramo.label(),
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
        color = onSurface.copy(alpha = 0.72f),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(onSurface.copy(alpha = 0.06f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
fun TrendChip(day: DayPrices, currentHour: Int) {
    val nextHour = (currentHour + 1) % 24
    val up = day.hours[nextHour].price >= day.hours[currentHour].price
    val trendTier = if (up) PriceTier.RED else PriceTier.GREEN
    val color = PrecioLuzTheme.colors.tierColor(trendTier)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (up) "↑" else "↓",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = color,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "${if (up) "Sube" else "Baja"} a las ${formatHour(nextHour)}:00",
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}
