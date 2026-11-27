package com.precioluz.app.domain.model

enum class PriceTier {
    GREEN,   // Barato    — 6 horas más baratas
    YELLOW,  // Moderado  — siguiente cuartil
    ORANGE,  // Caro      — siguiente cuartil
    RED;     // Muy caro  — 6 horas más caras

    fun label(): String = when (this) {
        GREEN -> "Barato"
        YELLOW -> "Moderado"
        ORANGE -> "Caro"
        RED -> "Muy caro"
    }
}
