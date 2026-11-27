package com.precioluz.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.PriceTier
import com.precioluz.app.domain.model.formatHour
import com.precioluz.app.domain.model.formatPrice
import com.precioluz.app.ui.theme.PrecioLuzTheme

@Composable
fun HourList(
    day: DayPrices,
    currentHour: Int?,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    val maxPrice = day.max.price.coerceAtLeast(0.0001)
    val cheapest3 = day.cheapest3Hours
    val dearest3 = day.dearest3Hours

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Las 24 horas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            PriceLegend()
            Spacer(Modifier.height(4.dp))

            day.hours.forEach { h ->
                val tierColor = colors.tierColor(h.tier)
                val tramoColor = colors.tramoColor(h.tramo)
                val isNow = currentHour != null && h.hour == currentHour
                val pct = (h.price / maxPrice).toFloat().coerceIn(0f, 1f)

                val mark = when {
                    h.hour in cheapest3 -> "💰"
                    h.hour in dearest3 -> "💀"
                    isNow -> "·"
                    else -> ""
                }
                val priceColor = when {
                    h.hour in cheapest3 || h.hour in dearest3 -> tierColor
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {}
                        .then(
                            if (isNow) {
                                Modifier.background(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = if (isNow) 8.dp else 0.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatHour(h.hour)}h",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(38.dp),
                    )

                    Row(
                        modifier = Modifier.width(66.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(tramoColor))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = h.tramo.label(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(pct)
                                .clip(RoundedCornerShape(999.dp))
                                .background(tierColor),
                        )
                    }

                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = mark,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(22.dp),
                    )

                    Text(
                        text = "${formatPrice(h.price)} €",
                        style = MaterialTheme.typography.bodyMedium,
                        color = priceColor,
                        modifier = Modifier.width(62.dp),
                    )
                }

                if (h.hour < 23) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        thickness = 0.5.dp,
                    )
                }
            }
        }
    }
}

@Composable
fun PriceLegend() {
    val colors = PrecioLuzTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PriceTier.entries.forEach { tier ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(colors.tierColor(tier)))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = tier.label(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
                )
            }
        }
    }
}
