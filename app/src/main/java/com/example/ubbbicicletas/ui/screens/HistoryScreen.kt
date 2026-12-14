package com.example.ubbbicicletas.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.data.local.ParkingStatus
import com.example.ubbbicicletas.data.repository.ParkingRecordDetail
import com.example.ubbbicicletas.data.repository.StudentStats
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbStatusTag
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.theme.StatusSuccess
import com.example.ubbbicicletas.ui.theme.StatusSuccessSurface
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbNavyDeep
import com.example.ubbbicicletas.ui.theme.UbbSky
import com.example.ubbbicicletas.ui.theme.UbbSkySoft
import com.example.ubbbicicletas.ui.theme.UbbSkyText
import com.example.ubbbicicletas.ui.util.Formatters

private enum class HistoryFilter(val label: String) {
    ALL("Todos"),
    ACTIVE("Activos"),
    COMPLETED("Completados")
}

@Composable
fun HistoryScreen(
    records: List<ParkingRecordDetail>,
    stats: StudentStats,
    onCheckOut: (Long) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filtered = remember(records, selectedFilter) {
        when (selectedFilter) {
            HistoryFilter.ALL -> records
            HistoryFilter.ACTIVE -> records.filter { it.record.isActive }
            HistoryFilter.COMPLETED -> records.filter { !it.record.isActive }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(title = "Historial")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Resumen institucional en azul UBB sólido (sin degradado)
            item {
                UbbSectionCard(containerColor = UbbNavy, borderColor = UbbNavyDeep) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 15.dp)
                    ) {
                        HistoryStatCell(
                            modifier = Modifier.weight(1f),
                            value = "${stats.totalTrips}",
                            label = "Registros",
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = Color.White.copy(alpha = 0.14f)
                        )
                        HistoryStatCell(
                            modifier = Modifier.weight(1f),
                            value = Formatters.formatTotalHours(stats.totalDurationMinutes),
                            label = "Acumulado",
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = Color.White.copy(alpha = 0.14f)
                        )
                        HistoryStatCell(
                            modifier = Modifier.weight(1f),
                            value = "${stats.estimatedCo2SavedKg} kg",
                            label = "CO₂ estimado",
                            valueColor = UbbSky,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Bicicletero frecuente",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Text(
                            text = stats.favoriteRackName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistoryFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    UbbSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Sin registros en esta vista",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.record.id }) { detail ->
                    ParkingHistoryCard(
                        detail = detail,
                        onCheckOut = { onCheckOut(detail.record.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryStatCell(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ParkingHistoryCard(
    detail: ParkingRecordDetail,
    onCheckOut: () -> Unit
) {
    val isActive = detail.record.isActive
    val (tagText, fgColor, bgColor) = when (detail.record.parkingStatus) {
        ParkingStatus.ACTIVE -> Triple(
            "Activo",
            StatusSuccess,
            StatusSuccessSurface
        )
        ParkingStatus.GUARD_RELEASED -> Triple(
            "Validado guardia",
            UbbSkyText,
            UbbSkySoft
        )
        ParkingStatus.COMPLETED -> Triple(
            "Completado",
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer
        )
    }

    UbbSectionCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${detail.rack?.nombre ?: "Campus UBB"} · Puesto #${detail.record.spotNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                UbbStatusTag(text = tagText, contentColor = fgColor, containerColor = bgColor)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsBike,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${detail.vehicle?.displayName ?: "Vehículo"} · ${detail.vehicle?.color ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = Formatters.formatDateTime(detail.record.checkInMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatDurationShort(detail.durationMillis),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (detail.record.guardNote.isNotBlank()) {
                Text(
                    text = "Nota: ${detail.record.guardNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isActive) {
                OutlinedButton(
                    onClick = onCheckOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Registrar salida", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
