package com.precioluz.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.precioluz.app.data.datastore.AppTheme
import com.precioluz.app.data.datastore.SettingsDataStore
import com.precioluz.app.domain.model.DayPrices
import com.precioluz.app.domain.model.MADRID_ZONE
import com.precioluz.app.domain.usecase.GetTodayPricesUseCase
import com.precioluz.app.domain.usecase.GetTomorrowPricesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime
import javax.inject.Inject

private fun mensajeError(e: Throwable): String {
    val msg = e.message ?: ""
    return when {
        msg.contains("NO_DATA") -> "No hay datos disponibles para esta fecha"
        msg.contains("HTTP 404") -> "Datos no disponibles"
        msg.contains("HTTP 5") -> "Error en el servidor. Inténtalo más tarde"
        msg.contains("UnknownHostException") ||
            msg.contains("Unable to resolve host") ||
            msg.contains("NetworkException") -> "Sin conexión a internet"
        msg.contains("timeout", ignoreCase = true) ||
            msg.contains("SocketTimeout") -> "Tiempo de espera agotado. Comprueba tu conexión"
        else -> "No se pudieron cargar los precios. Inténtalo de nuevo"
    }
}

@Immutable
data class PrecioLuzUiState(
    val today: DayPrices? = null,
    val tomorrow: DayPrices? = null,
    val currentHour: Int = ZonedDateTime.now(MADRID_ZONE).hour,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val tomorrowNotReady: Boolean = false,
)

@HiltViewModel
class PrecioLuzViewModel @Inject constructor(
    private val getTodayPrices: GetTodayPricesUseCase,
    private val getTomorrowPrices: GetTomorrowPricesUseCase,
    private val settings: SettingsDataStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrecioLuzUiState())
    val uiState: StateFlow<PrecioLuzUiState> = _uiState.asStateFlow()

    val theme: StateFlow<AppTheme> = settings.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppTheme.AUTO)

    private var refreshJob: Job? = null

    init {
        load(forceRefresh = false)
        startHourlyClock()
    }

    fun refresh() {
        load(forceRefresh = true)
    }

    private fun load(forceRefresh: Boolean) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val hasData = _uiState.value.today != null
            _uiState.update {
                it.copy(
                    isLoading = !hasData,
                    isRefreshing = forceRefresh && hasData,
                    error = null,
                )
            }

            // Hoy primero: si hace fetch al servidor, rellena Room para hoy y mañana en una sola llamada.
            val todayResult = runCatching { getTodayPrices(forceRefresh).firstOrNull() }.getOrNull()
            todayResult
                ?.onSuccess { day -> _uiState.update { it.copy(today = day, error = null) } }
                ?.onFailure { e -> _uiState.update { it.copy(error = mensajeError(e)) } }

            // Mañana aprovecha el caché recién guardado si ya está publicado.
            val tomorrowResult = runCatching { getTomorrowPrices(forceRefresh = false).firstOrNull() }.getOrNull()
            tomorrowResult
                ?.onSuccess { day ->
                    _uiState.update {
                        it.copy(
                            tomorrow = day,
                            tomorrowNotReady = day == null,
                            isLoading = false,
                            isRefreshing = false,
                        )
                    }
                }
                ?.onFailure {
                    _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
                }
                ?: _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
        }
    }

    // Mantiene la hora PVPC sincronizada con Europe/Madrid aunque la app quede abierta.
    private fun startHourlyClock() {
        viewModelScope.launch {
            while (isActive) {
                val now = ZonedDateTime.now(MADRID_ZONE)
                val nextHour = now.plusHours(1).withMinute(0).withSecond(1).withNano(0)
                val waitMs = Duration.between(now, nextHour).toMillis().coerceAtLeast(1_000L)
                delay(waitMs)

                val updated = ZonedDateTime.now(MADRID_ZONE)
                val currentTodayDate = _uiState.value.today?.date
                _uiState.update { it.copy(currentHour = updated.hour) }

                // Al cambiar de día o al pasar las 20:15 recargamos automáticamente.
                if (currentTodayDate != null && currentTodayDate != updated.toLocalDate()) {
                    load(forceRefresh = true)
                } else if (updated.hour == 20 && _uiState.value.tomorrow == null) {
                    load(forceRefresh = false)
                }
            }
        }
    }

    fun cycleTheme() {
        viewModelScope.launch {
            settings.setTheme(
                when (theme.value) {
                    AppTheme.AUTO -> AppTheme.LIGHT
                    AppTheme.LIGHT -> AppTheme.DARK
                    AppTheme.DARK -> AppTheme.AUTO
                },
            )
        }
    }
}
