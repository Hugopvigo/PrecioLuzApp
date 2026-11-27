package com.precioluz.app.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate

@Immutable
data class DayPrices(
    val date: LocalDate,
    val hours: List<HourPrice>,     // siempre 24 elementos, índice = hora
    val avg: Double,
    val min: HourPrice,
    val max: HourPrice,
    val bestWindow: IntRange,       // 2 horas contiguas más baratas
    val worstWindow: IntRange,
    val cheapest3Hours: Set<Int> = hours.sortedBy { it.price }.take(3).map { it.hour }.toSet(),
    val dearest3Hours: Set<Int> = hours.sortedByDescending { it.price }.take(3).map { it.hour }.toSet(),
)
