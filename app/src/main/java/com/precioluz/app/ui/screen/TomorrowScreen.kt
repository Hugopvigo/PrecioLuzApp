package com.precioluz.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.formatEsLongDate
import com.precioluz.app.domain.model.formatEsShortDate
import com.precioluz.app.ui.components.HeroPriceCard
import com.precioluz.app.ui.components.HourList
import com.precioluz.app.ui.components.PriceChart
import com.precioluz.app.ui.components.RecoCard
import com.precioluz.app.ui.components.StatRow
import com.precioluz.app.ui.theme.PrecioLuzTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TomorrowScreen(
    day: DayPrices?,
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
        if (day == null) {
            NotReadyYet(Modifier.fillMaxSize())
            return@PullToRefreshBox
        }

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
                                text = "Mañana",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = formatEsLongDate(day.date),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                            )
                        }
                        Text(
                            text = "Previsión",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                        )
                    }
                }

                item(key = "hero", contentType = "hero") {
                    HeroPriceCard(day = day, currentHour = 0, isToday = false)
                }
                item(key = "stats", contentType = "stats") {
                    StatRow(day = day)
                }
                item(key = "reco", contentType = "reco") {
                    RecoCard(day = day, currentHour = null)
                }
                item(key = "chart", contentType = "chart") {
                    PriceChart(day = day, currentHour = null)
                }
                item(key = "hours", contentType = "hours") {
                    HourList(day = day, currentHour = null)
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
private fun NotReadyYet(modifier: Modifier) {
    Box(
        modifier = modifier.verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⏳", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Los precios de mañana se publican\naproximadamente a las 20:15",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TomorrowNotReadyPreview() {
    PrecioLuzTheme {
        TomorrowScreen(
            day = null,
            isRefreshing = false,
            onRefresh = {},
        )
    }
}
