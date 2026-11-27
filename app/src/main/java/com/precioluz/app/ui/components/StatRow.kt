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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.Tramo
import com.precioluz.app.domain.model.formatHourRange
import com.precioluz.app.domain.model.formatPrice
import com.precioluz.app.ui.theme.PrecioLuzTheme

// Mínima / media / máxima del día.
@Composable
fun StatRow(
    day: DayPrices,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        StatCard(
            label = "Mínima",
            price = day.min.price,
            subLabel = formatHourRange(day.min.hour),
            dotColor = colors.tramoColor(Tramo.VALLE),
            modifier = Modifier.weight(1f),
        )
        StatCard(
            label = "Media",
            price = day.avg,
            subLabel = "€/kWh",
            dotColor = null,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            label = "Máxima",
            price = day.max.price,
            subLabel = formatHourRange(day.max.hour),
            dotColor = colors.tramoColor(Tramo.PUNTA),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    price: Double,
    subLabel: String,
    dotColor: Color?,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dotColor != null) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                    Spacer(Modifier.size(5.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = formatPrice(price),
                style = MaterialTheme.typography.headlineSmall,
                color = dotColor ?: MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f),
            )
        }
    }
}
