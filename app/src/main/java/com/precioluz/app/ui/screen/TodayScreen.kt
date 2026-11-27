package com.precioluz.app.ui.screen

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.HourPrice
import com.precioluz.app.domain.model.PriceTier
import com.precioluz.app.domain.model.Tramo
import com.precioluz.app.domain.model.formatEsLongDate
import com.precioluz.app.domain.model.formatEsShortDate
import com.precioluz.app.ui.components.HeroPriceCard
import com.precioluz.app.ui.components.HourList
import com.precioluz.app.ui.components.PriceChart
import com.precioluz.app.ui.components.RecoCard
import com.precioluz.app.ui.components.StatRow
import com.precioluz.app.ui.theme.LiveGreen
import com.precioluz.app.ui.theme.PrecioLuzTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    day: DayPrices,
    currentHour: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = navBarBottom + 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "header", contentType = "header") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(
                                text = "Hoy",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = formatEsLongDate(day.date),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                            )
                        }
                        LiveIndicator()
                    }
                }

                item(key = "hero", contentType = "hero") {
                    HeroPriceCard(day = day, currentHour = currentHour, isToday = true)
                }
                item(key = "stats", contentType = "stats") {
                    StatRow(day = day)
                }
                item(key = "reco", contentType = "reco") {
                    RecoCard(day = day, currentHour = currentHour)
                }
                item(key = "chart", contentType = "chart") {
                    PriceChart(day = day, currentHour = currentHour)
                }
                item(key = "hours", contentType = "hours") {
                    HourList(day = day, currentHour = currentHour)
                }
                item(key = "footer", contentType = "footer") {
                    Text(
                        text = "Datos PVPC · ${formatEsShortDate(day.date)} · precios con impuestos incluidos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.44f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun LiveIndicator() {
    val infinite = rememberInfiniteTransition(label = "live_ping")
    val pingScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 2.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ping_scale",
    )
    val pingAlpha by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ping_alpha",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dotR = 3.5.dp.toPx()
                drawCircle(color = LiveGreen.copy(alpha = pingAlpha), radius = dotR * pingScale)
                drawCircle(color = LiveGreen, radius = dotR)
            }
        }
        Text(
            text = "En directo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
        )
    }
}

@PreviewLightDark
@Composable
private fun TodayScreenPreview() {
    val sampleHours = List(24) { h ->
        val price = 0.08 + (h % 8) * 0.025
        HourPrice(
            hour = h,
            price = price,
            tramo = when {
                h < 8 -> Tramo.VALLE
                h in 10..13 || h in 18..21 -> Tramo.PUNTA
                else -> Tramo.LLANO
            },
            tier = PriceTier.entries[(h / 6).coerceAtMost(3)],
        )
    }
    val sampleDay = DayPrices(
        date = LocalDate.of(2026, 11, 25),
        hours = sampleHours,
        avg = sampleHours.map { it.price }.average(),
        min = sampleHours.minBy { it.price },
        max = sampleHours.maxBy { it.price },
        bestWindow = 2..3,
        worstWindow = 19..20,
    )
    PrecioLuzTheme {
        TodayScreen(
            day = sampleDay,
            currentHour = 14,
            isRefreshing = false,
            onRefresh = {},
        )
    }
}
