package com.precioluz.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.precioluz.app.ui.theme.PrecioLuzTheme

// Píldora flotante de Hoy/Mañana sincronizada con el HorizontalPager.
@Composable
fun FloatingTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    val shape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .width(214.dp)
            .clip(shape)
            .background(colors.controlBg)
            .border(1.dp, colors.cardBorder, shape),
    ) {
        BoxWithConstraints(modifier = Modifier.padding(4.dp)) {
            val halfWidth = maxWidth / 2
            val pillOffset by animateDpAsState(
                targetValue = if (selectedTab == 0) 0.dp else halfWidth,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioNoBouncy,
                ),
                label = "tab_pill",
            )
            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(halfWidth)
                    .height(44.dp)
                    .clip(shape)
                    .background(colors.pillActiveBg),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TabItem(
                    label = "Hoy",
                    icon = Icons.Rounded.LightMode,
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    modifier = Modifier.weight(1f),
                )
                TabItem(
                    label = "Mañana",
                    icon = Icons.Rounded.NightsStay,
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrecioLuzTheme.colors
    val tint = if (selected) colors.textPrimary else colors.textMuted

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(999.dp))
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.width(17.dp), tint = tint)
            Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
        }
    }
}

@PreviewLightDark
@Composable
private fun FloatingTabBarPreview() {
    PrecioLuzTheme {
        FloatingTabBar(selectedTab = 0, onTabSelected = {})
    }
}
