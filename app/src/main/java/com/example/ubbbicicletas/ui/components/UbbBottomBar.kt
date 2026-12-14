package com.example.ubbbicicletas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ubbbicicletas.ui.theme.UbbBlueMid
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbSky

data class BottomNavItemSpec<T>(
    val tab: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Barra de navegación inferior en paleta institucional UBB (Azul + Blanco + Celeste)
 * con botón central circular sobresaliente y doble anillo concéntrico.
 */
@Composable
fun <T> UbbCurvedBottomBar(
    leftItems: List<BottomNavItemSpec<T>>,
    rightItems: List<BottomNavItemSpec<T>>,
    centerItem: BottomNavItemSpec<T>,
    selectedTab: T,
    onSelect: (T) -> Unit
) {
    val barBg = UbbNavy
    val activeTint = UbbSky
    val inactiveTint = Color.White.copy(alpha = 0.62f)

    val centerSelected = selectedTab == centerItem.tab
    val outerRingColor = Color.White
    val middleRingColor = if (centerSelected) {
        UbbSky.copy(alpha = 0.55f)
    } else {
        UbbSky.copy(alpha = 0.35f)
    }
    val innerCoreColor = if (centerSelected) UbbSky else UbbBlueMid
    val centerIconTint = Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = barBg,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(68.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leftItems.forEach { item ->
                        BottomBarTabItem(
                            item = item,
                            selected = selectedTab == item.tab,
                            activeColor = activeTint,
                            inactiveColor = inactiveTint,
                            onClick = { onSelect(item.tab) }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(84.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rightItems.forEach { item ->
                        BottomBarTabItem(
                            item = item,
                            selected = selectedTab == item.tab,
                            activeColor = activeTint,
                            inactiveColor = inactiveTint,
                            onClick = { onSelect(item.tab) }
                        )
                    }
                }
            }
        }

        // Botón central circular sobresaliente con doble anillo concéntrico
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(76.dp)
                .clip(CircleShape)
                .background(outerRingColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onSelect(centerItem.tab) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(middleRingColor),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(innerCoreColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (centerSelected) centerItem.selectedIcon else centerItem.unselectedIcon,
                        contentDescription = centerItem.label,
                        tint = centerIconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> BottomBarTabItem(
    item: BottomNavItemSpec<T>,
    selected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit
) {
    val tint = if (selected) activeColor else inactiveColor
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
