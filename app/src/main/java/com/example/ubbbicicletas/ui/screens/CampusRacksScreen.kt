package com.example.ubbbicicletas.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.repository.GuardAlertDetail
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.ui.components.CallGuardDialog
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbStatusTag
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.theme.StatusDanger
import com.example.ubbbicicletas.ui.theme.StatusDangerSurface
import com.example.ubbbicicletas.ui.theme.StatusSuccess
import com.example.ubbbicicletas.ui.theme.StatusSuccessSurface
import com.example.ubbbicicletas.ui.theme.StatusWarning
import com.example.ubbbicicletas.ui.theme.StatusWarningSurface
import com.example.ubbbicicletas.ui.theme.UbbNavy
import kotlin.math.roundToInt

private enum class RackFilter(val label: String) {
    ALL("Todos"),
    ROOF("Con techo"),
    GUARD("Con guardia"),
    CAMERAS("Con cámaras")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CampusRacksScreen(
    currentUserId: Long,
    racks: List<RackAvailability>,
    guards: List<UserEntity>,
    activeGuardAlert: GuardAlertDetail?,
    onCallGuard: (
        rackId: Long,
        spotNumber: Int?,
        reason: String,
        note: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onSelectSpotToScan: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(RackFilter.ALL) }
    var inspectedRackId by remember { mutableStateOf<Long?>(null) }
    var callGuardRackId by remember { mutableStateOf<Long?>(null) }

    val filteredRacks = remember(racks, selectedFilter) {
        when (selectedFilter) {
            RackFilter.ALL -> racks
            RackFilter.ROOF -> racks.filter { it.rack.tieneTecho }
            RackFilter.GUARD -> racks.filter { it.rack.tieneGuardia }
            RackFilter.CAMERAS -> racks.filter { it.rack.tieneCamaras }
        }
    }

    val inspectedRack = remember(racks, inspectedRackId) {
        racks.firstOrNull { it.rack.id == inspectedRackId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(title = "Bicicleteros")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CampusSchematicMap(
                    racks = racks,
                    selectedRackId = inspectedRackId,
                    onRackClick = { inspectedRackId = it.rack.id }
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RackFilter.entries) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            items(filteredRacks, key = { it.rack.id }) { item ->
                RackAvailabilityCard(
                    availability = item,
                    onClick = { inspectedRackId = item.rack.id }
                )
            }
        }
    }

    if (inspectedRack != null) {
        ModalBottomSheet(
            onDismissRequest = { inspectedRackId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inspectedRack.rack.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${inspectedRack.rack.zona} · ${inspectedRack.rack.horario}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RackAvailabilityTag(
                        available = inspectedRack.availableCount,
                        total = inspectedRack.rack.capacidadTotal,
                        ratio = inspectedRack.occupancyRatio
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    SpotLegendDot(StatusSuccess, "Libre")
                    SpotLegendDot(StatusDanger, "Ocupado")
                    SpotLegendDot(UbbNavy, "Tu puesto")
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    inspectedRack.spotRange.forEach { spotNumber ->
                        val activeDetail = inspectedRack.occupiedSpots[spotNumber]
                        val isMine = activeDetail?.record?.userId == currentUserId
                        val isOccupied = activeDetail != null

                        val bgColor = when {
                            isMine -> UbbNavy
                            isOccupied -> StatusDangerSurface
                            else -> StatusSuccessSurface
                        }
                        val fgColor = when {
                            isMine -> Color.White
                            isOccupied -> StatusDanger
                            else -> StatusSuccess
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .border(
                                    width = 1.dp,
                                    color = fgColor.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    inspectedRackId = null
                                    onSelectSpotToScan("UBB-BICI-Estacionamiento:$spotNumber")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$spotNumber",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = fgColor
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedButton(
                    onClick = {
                        val targetId = inspectedRack.rack.id
                        inspectedRackId = null
                        callGuardRackId = targetId
                    },
                    enabled = activeGuardAlert == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StatusDangerSurface,
                        contentColor = StatusDanger
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (activeGuardAlert != null) {
                            "Ya tienes un llamado activo"
                        } else {
                            "Llamar guardia a este bicicletero"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (callGuardRackId != null && racks.isNotEmpty()) {
        CallGuardDialog(
            racks = racks,
            guards = guards,
            initialRackId = callGuardRackId,
            initialSpotNumber = null,
            onDismiss = { callGuardRackId = null },
            onSubmit = { rackId, spotNumber, reason, note, onErr ->
                onCallGuard(
                    rackId,
                    spotNumber,
                    reason,
                    note,
                    { callGuardRackId = null },
                    onErr
                )
            }
        )
    }
}

@Composable
private fun CampusSchematicMap(
    racks: List<RackAvailability>,
    selectedRackId: Long?,
    onRackClick: (RackAvailability) -> Unit
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val canvasBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)

    UbbSectionCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Plano del campus",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Av. Collao 1202",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(canvasBg)
                    .border(1.dp, gridColor, RoundedCornerShape(10.dp))
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Área verde central del campus
                    drawRoundRect(
                        color = StatusSuccess.copy(alpha = 0.08f),
                        topLeft = Offset(size.width * 0.06f, size.height * 0.07f),
                        size = Size(size.width * 0.88f, size.height * 0.78f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                    )

                    // Grilla arquitectónica sutil
                    val cols = 6
                    val rows = 4
                    for (i in 1 until cols) {
                        val x = size.width * (i.toFloat() / cols)
                        drawLine(gridColor.copy(alpha = 0.35f), Offset(x, 0f), Offset(x, size.height * 0.87f), strokeWidth = 1f)
                    }
                    for (j in 1 until rows) {
                        val y = size.height * (j.toFloat() / rows)
                        drawLine(gridColor.copy(alpha = 0.35f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }

                    // Franja Av. Collao al borde inferior
                    drawRect(
                        color = UbbNavy.copy(alpha = 0.10f),
                        topLeft = Offset(0f, size.height * 0.87f),
                        size = Size(size.width, size.height * 0.13f)
                    )
                    drawLine(
                        color = UbbNavy.copy(alpha = 0.25f),
                        start = Offset(0f, size.height * 0.87f),
                        end = Offset(size.width, size.height * 0.87f),
                        strokeWidth = 2f
                    )

                    // Bloques esquemáticos de edificios principales
                    val buildingColor = UbbNavy.copy(alpha = 0.09f)
                    drawRoundRect(buildingColor, Offset(size.width * 0.14f, size.height * 0.15f), Size(size.width * 0.22f, size.height * 0.22f), androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                    drawRoundRect(buildingColor, Offset(size.width * 0.61f, size.height * 0.12f), Size(size.width * 0.24f, size.height * 0.21f), androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                    drawRoundRect(buildingColor, Offset(size.width * 0.39f, size.height * 0.38f), Size(size.width * 0.21f, size.height * 0.23f), androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                    drawRoundRect(buildingColor, Offset(size.width * 0.65f, size.height * 0.61f), Size(size.width * 0.22f, size.height * 0.20f), androidx.compose.ui.geometry.CornerRadius(8f, 8f))

                    // Senderos / ciclovías internas
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawLine(
                        color = UbbNavy.copy(alpha = 0.40f),
                        start = Offset(size.width * 0.14f, size.height * 0.27f),
                        end = Offset(size.width * 0.84f, size.height * 0.24f),
                        strokeWidth = 3f,
                        pathEffect = dash
                    )
                    drawLine(
                        color = UbbNavy.copy(alpha = 0.40f),
                        start = Offset(size.width * 0.49f, size.height * 0.14f),
                        end = Offset(size.width * 0.49f, size.height * 0.87f),
                        strokeWidth = 3f,
                        pathEffect = dash
                    )
                    drawLine(
                        color = UbbNavy.copy(alpha = 0.40f),
                        start = Offset(size.width * 0.16f, size.height * 0.72f),
                        end = Offset(size.width * 0.84f, size.height * 0.70f),
                        strokeWidth = 3f,
                        pathEffect = dash
                    )
                }

                racks.forEach { item ->
                    val statusColor = occupancyColor(item.occupancyRatio)
                    val isSelected = selectedRackId == item.rack.id
                    val x = (widthPx * item.rack.posX).roundToInt()
                    val y = (heightPx * item.rack.posY).roundToInt()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset { IntOffset(x - 38, y - 30) }
                            .clickable { onRackClick(item) }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = statusColor,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier.size(if (isSelected) 36.dp else 32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${item.availableCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = item.rack.codigo,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RackAvailabilityCard(
    availability: RackAvailability,
    onClick: () -> Unit
) {
    val rack = availability.rack
    val barColor = occupancyColor(availability.occupancyRatio)

    val metadata = buildList {
        add(rack.horario)
        if (rack.tieneTecho) add("Techo")
        if (rack.tieneCamaras) add("Cámaras")
        if (rack.tieneGuardia) add("Guardia")
    }.joinToString(" · ")

    UbbSectionCard(onClick = onClick) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rack.nombre,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = rack.zona,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RackAvailabilityTag(
                    available = availability.availableCount,
                    total = rack.capacidadTotal,
                    ratio = availability.occupancyRatio
                )
            }

            LinearProgressIndicator(
                progress = { availability.occupancyRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Butt
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "#${rack.spotStartNumber}–${rack.spotStartNumber + rack.capacidadTotal - 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RackAvailabilityTag(
    available: Int,
    total: Int,
    ratio: Float
) {
    val fg = occupancyColor(ratio)
    val bg = when {
        ratio >= 0.85f -> StatusDangerSurface
        ratio >= 0.55f -> StatusWarningSurface
        else -> StatusSuccessSurface
    }
    UbbStatusTag(
        text = "$available/$total libres",
        contentColor = fg,
        containerColor = bg
    )
}

@Composable
private fun SpotLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun occupancyColor(ratio: Float): Color = when {
    ratio >= 0.85f -> StatusDanger
    ratio >= 0.55f -> StatusWarning
    else -> StatusSuccess
}
