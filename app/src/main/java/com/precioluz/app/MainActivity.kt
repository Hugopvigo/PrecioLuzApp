package com.precioluz.app

import android.Manifest
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.precioluz.app.data.datastore.AppTheme
import com.precioluz.app.ui.components.AuroraBackground
import com.precioluz.app.ui.components.FloatingTabBar
import com.precioluz.app.ui.components.GlassCard
import com.precioluz.app.ui.screen.TodayScreen
import com.precioluz.app.ui.screen.TomorrowScreen
import com.precioluz.app.ui.settings.SettingsSheet
import com.precioluz.app.ui.settings.SettingsViewModel
import com.precioluz.app.ui.theme.BrandOrangeEnd
import com.precioluz.app.ui.theme.BrandOrangeStart
import com.precioluz.app.ui.theme.PrecioLuzTheme
import com.precioluz.app.ui.viewmodel.PrecioLuzUiState
import com.precioluz.app.ui.viewmodel.PrecioLuzViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: PrecioLuzViewModel = hiltViewModel()
            val settingsVm: SettingsViewModel = hiltViewModel()
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val theme by vm.theme.collectAsStateWithLifecycle()

            val isDark = when (theme) {
                AppTheme.AUTO -> isSystemInDarkTheme()
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }

            // Edge-to-Edge moderno (SDK 35/36): adapta iconos de status y navigation bar al tema.
            DisposableEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                onDispose {}
            }

            PrecioLuzTheme(appTheme = theme) {
                PrecioLuzApp(
                    uiState = uiState,
                    appTheme = theme,
                    onCycleTheme = vm::cycleTheme,
                    onRefresh = vm::refresh,
                    settingsVm = settingsVm,
                )
            }
        }
    }
}

@Composable
fun PrecioLuzApp(
    uiState: PrecioLuzUiState,
    appTheme: AppTheme,
    onCycleTheme: () -> Unit,
    onRefresh: () -> Unit,
    settingsVm: SettingsViewModel,
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* si se deniega, los ajustes siguen guardados y se puede reintentar */ }

    LaunchedEffect(Unit) { settingsVm.sync() }

    // Predictive Back: desde la pestaña Mañana vuelve a Hoy antes de cerrar la app.
    BackHandler(enabled = pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(modifier = Modifier.fillMaxSize())

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = BrandOrangeEnd,
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppHeader(
                    appTheme = appTheme,
                    onCycleTheme = onCycleTheme,
                    onOpenSettings = { showSettings = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )

                uiState.error?.let { error ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRefresh) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Reintentar")
                            }
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) { page ->
                    when (page) {
                        0 -> uiState.today?.let { day ->
                            TodayScreen(
                                day = day,
                                currentHour = uiState.currentHour,
                                isRefreshing = uiState.isRefreshing,
                                onRefresh = onRefresh,
                            )
                        }
                        1 -> TomorrowScreen(
                            day = uiState.tomorrow,
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = onRefresh,
                        )
                    }
                }
            }
        }

        FloatingTabBar(
            selectedTab = pagerState.currentPage,
            onTabSelected = { page ->
                scope.launch { pagerState.animateScrollToPage(page) }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        )
    }

    if (showSettings) {
        SettingsSheet(
            uiState = settingsState,
            onDismiss = { showSettings = false },
            onNotifyTomorrowChanged = settingsVm::setNotifyTomorrow,
            onNotifyDailyChanged = settingsVm::setNotifyDaily,
            onEnableNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )
    }
}

@Composable
fun AppHeader(
    appTheme: AppTheme,
    onCycleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(BrandOrangeStart, BrandOrangeEnd),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("PrecioLuz", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "Precio de la luz · PVPC",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
            )
        }
        Spacer(Modifier.weight(1f))

        IconButton(
            onClick = onCycleTheme,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.controlBg),
        ) {
            Icon(
                imageVector = when (appTheme) {
                    AppTheme.AUTO -> Icons.Rounded.AutoAwesome
                    AppTheme.LIGHT -> Icons.Rounded.LightMode
                    AppTheme.DARK -> Icons.Rounded.NightsStay
                },
                contentDescription = "Cambiar tema",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(6.dp))
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.controlBg),
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = "Ajustes", tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}
