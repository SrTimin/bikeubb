package com.example.ubbbicicletas.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.CaptureActivityPortrait
import com.example.ubbbicicletas.data.local.GuardAlertStatus
import com.example.ubbbicicletas.data.local.IncidentEntity
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.repository.GuardAlertDetail
import com.example.ubbbicicletas.data.repository.GuardVerifyResult
import com.example.ubbbicicletas.data.repository.IncidentDetail
import com.example.ubbbicicletas.data.repository.ParkingRecordDetail
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.ui.components.GuardDispatchAlertCard
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbSectionLabel
import com.example.ubbbicicletas.ui.components.UbbStatusTag
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.theme.StatusDanger
import com.example.ubbbicicletas.ui.theme.StatusDangerSurface
import com.example.ubbbicicletas.ui.theme.StatusSuccess
import com.example.ubbbicicletas.ui.theme.StatusSuccessSurface
import com.example.ubbbicicletas.ui.theme.StatusWarning
import com.example.ubbbicicletas.ui.theme.StatusWarningSurface
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbNavyDeep
import com.example.ubbbicicletas.ui.theme.UbbSky
import com.example.ubbbicicletas.ui.util.Formatters
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun GuardDashboardScreen(
    guardUser: UserEntity,
    allGuards: List<UserEntity>,
    allGuardAlerts: List<GuardAlertDetail>,
    assignedAlerts: List<GuardAlertDetail>,
    mutedAlertIds: Set<Long>,
    activeRecords: List<ParkingRecordDetail>,
    racks: List<RackAvailability>,
    incidents: List<IncidentDetail>,
    onSwitchGuard: (Long) -> Unit,
    onAcknowledgeAlert: (Long) -> Unit,
    onSilenceAlert: (Long) -> Unit,
    onResolveAlert: (Long) -> Unit,
    onSwitchToStudentDemo: () -> Unit,
    onReleaseByGuard: (recordId: Long, note: String) -> Unit,
    onQuickReportIncident: (rackId: Long, spotNumber: Int?, recordId: Long?) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var releasingRecord by remember { mutableStateOf<ParkingRecordDetail?>(null) }

    val totalCapacity = remember(racks) { racks.sumOf { it.rack.capacidadTotal }.coerceAtLeast(1) }
    val occupancyPct = ((activeRecords.size * 100f) / totalCapacity).toInt()
    val openIncidentsCount = remember(incidents) { incidents.count { !it.incident.resolved } }

    val filteredRecords = remember(activeRecords, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            activeRecords
        } else {
            activeRecords.filter { detail ->
                (detail.user?.nombre?.lowercase()?.contains(q) == true) ||
                    (detail.user?.rut?.lowercase()?.contains(q) == true) ||
                    (detail.vehicle?.displayName?.lowercase()?.contains(q) == true) ||
                    (detail.vehicle?.color?.lowercase()?.contains(q) == true) ||
                    (detail.rack?.nombre?.lowercase()?.contains(q) == true) ||
                    detail.record.spotNumber.toString().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(
            title = "Control Campus",
            badgeText = "GUARDIA"
        ) {
            IconButton(
                onClick = onSwitchToStudentDemo,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = "Vista Estudiante",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onLogout,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Salir",
                    tint = Color.White
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Selector de guardia en turno (permite comprobar el despacho al guardia más cercano)
            if (allGuards.size > 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        UbbSectionLabel(text = "Guardia en turno · ${guardUser.guardZone.ifBlank { "Campus Concepción" }}")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allGuards, key = { it.id }) { guard ->
                                val hasActiveAlert = allGuardAlerts.any {
                                    it.alert.guardId == guard.id && it.alert.isActive
                                }
                                val hasPendingAlarm = allGuardAlerts.any {
                                    it.alert.guardId == guard.id && it.alert.alertStatus == GuardAlertStatus.PENDING
                                }
                                FilterChip(
                                    selected = guard.id == guardUser.id,
                                    onClick = { if (guard.id != guardUser.id) onSwitchGuard(guard.id) },
                                    leadingIcon = if (hasActiveAlert) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = if (hasPendingAlarm) StatusDanger else StatusSuccess,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    label = { Text(guard.nombre.substringBefore(" ")) }
                                )
                            }
                        }
                    }
                }
            }

            // Alarmas activas asignadas a este guardia (más cercano al bicicletero)
            if (assignedAlerts.isNotEmpty()) {
                item {
                    UbbSectionLabel(text = "Llamados asignados (${assignedAlerts.size})")
                }
                items(assignedAlerts, key = { "alert_${it.alert.id}" }) { detail ->
                    GuardDispatchAlertCard(
                        detail = detail,
                        isMuted = detail.alert.id in mutedAlertIds,
                        onAcknowledge = { onAcknowledgeAlert(detail.alert.id) },
                        onSilence = { onSilenceAlert(detail.alert.id) },
                        onResolve = { onResolveAlert(detail.alert.id) }
                    )
                }
            }

            // Resumen institucional en azul UBB sólido
            item {
                UbbSectionCard(containerColor = UbbNavy, borderColor = UbbNavyDeep) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 15.dp)
                    ) {
                        GuardMetricCell(
                            modifier = Modifier.weight(1f),
                            value = "${activeRecords.size}",
                            label = "Estacionadas",
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = Color.White.copy(alpha = 0.14f)
                        )
                        GuardMetricCell(
                            modifier = Modifier.weight(1f),
                            value = "$occupancyPct%",
                            label = "Ocupación",
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = Color.White.copy(alpha = 0.14f)
                        )
                        GuardMetricCell(
                            modifier = Modifier.weight(1f),
                            value = "$openIncidentsCount",
                            label = "Alertas abiertas",
                            valueColor = if (openIncidentsCount > 0) UbbSky else Color.White,
                            labelColor = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar estudiante, RUT, vehículo o puesto...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                UbbSectionLabel(text = "Vehículos estacionados (${filteredRecords.size})")
            }

            if (filteredRecords.isEmpty()) {
                item {
                    UbbSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No se encontraron registros activos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.record.id }) { detail ->
                    GuardActiveRecordCard(
                        detail = detail,
                        onValidateRelease = { releasingRecord = detail },
                        onReportAlert = {
                            onQuickReportIncident(
                                detail.record.rackId,
                                detail.record.spotNumber,
                                detail.record.id
                            )
                        }
                    )
                }
            }
        }
    }

    if (releasingRecord != null) {
        val target = releasingRecord!!
        var note by remember(target.record.id) { mutableStateOf("Retiro verificado con credencial UBB") }
        AlertDialog(
            onDismissRequest = { releasingRecord = null },
            title = { Text("Validar retiro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Estudiante: ${target.user?.nombre ?: "-"}\n" +
                            "Vehículo: ${target.vehicle?.displayName ?: "-"} (${target.vehicle?.color ?: "-"})\n" +
                            "Puesto: #${target.record.spotNumber} (${target.rack?.nombre ?: "-"})"
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Observación") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        releasingRecord = null
                        onReleaseByGuard(target.record.id, note)
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { releasingRecord = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun GuardMetricCell(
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
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
    }
}

@Composable
private fun GuardActiveRecordCard(
    detail: ParkingRecordDetail,
    onValidateRelease: () -> Unit,
    onReportAlert: () -> Unit
) {
    UbbSectionCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UbbStatusTag(
                        text = "${detail.rack?.codigo ?: "UBB"} · PUESTO #${detail.record.spotNumber}",
                        contentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Text(
                        text = "Hace ${Formatters.formatDurationShort(detail.durationMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = detail.user?.nombre ?: "Estudiante",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${detail.user?.carrera ?: ""} · RUT ${detail.user?.rut ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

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
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!detail.user?.telefono.isNullOrBlank()) {
                    Text(
                        text = "Tel: ${detail.user?.telefono}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReportAlert,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Incidencia", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onValidateRelease,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Validar retiro", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun GuardVerifyScreen(
    activeRecords: List<ParkingRecordDetail>,
    verifyResult: GuardVerifyResult?,
    onVerifyQr: (String) -> Unit,
    onClearResult: () -> Unit,
    onReleaseByGuard: (Long, String) -> Unit
) {
    var codeInput by remember { mutableStateOf("UBB-BICI-Estacionamiento:24") }
    val qrLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        if (!result.contents.isNullOrBlank()) {
            codeInput = result.contents
            onVerifyQr(result.contents)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(title = "Verificar QR")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                UbbSectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val opts = ScanOptions().apply {
                                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                    setPrompt("Escanea el QR del puesto")
                                    setBeepEnabled(false)
                                    setCaptureActivity(CaptureActivityPortrait::class.java)
                                }
                                qrLauncher.launch(opts)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Escanear con cámara", fontWeight = FontWeight.SemiBold)
                        }

                        if (activeRecords.isNotEmpty()) {
                            Text(
                                text = "Puestos ocupados ahora:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(activeRecords, key = { it.record.id }) { rec ->
                                    FilterChip(
                                        selected = codeInput.endsWith(":${rec.record.spotNumber}"),
                                        onClick = {
                                            val code = "UBB-BICI-Estacionamiento:${rec.record.spotNumber}"
                                            codeInput = code
                                            onVerifyQr(code)
                                        },
                                        label = { Text("${rec.rack?.codigo ?: "UBB"} #${rec.record.spotNumber}") }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it },
                            label = { Text("Código QR o número de puesto") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedButton(
                            onClick = { onVerifyQr(codeInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Consultar puesto", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (verifyResult != null) {
                item {
                    when (verifyResult) {
                        is GuardVerifyResult.OccupiedSpot -> {
                            val d = verifyResult.detail
                            UbbSectionCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Puesto #${d.record.spotNumber} · ${d.rack?.nombre ?: ""}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        UbbStatusTag(
                                            text = "Verificado",
                                            contentColor = StatusSuccess,
                                            containerColor = StatusSuccessSurface
                                        )
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.PersonOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(d.user?.nombre ?: "-", fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "${d.user?.carrera ?: ""} · RUT ${d.user?.rut ?: "-"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                "${d.user?.telefono ?: ""} · ${d.user?.correoInstitucional ?: ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Rounded.DirectionsBike, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                "${d.vehicle?.displayName ?: "-"} · ${d.vehicle?.color ?: "-"}",
                                                fontWeight = FontWeight.Medium
                                            )
                                            if (!d.vehicle?.numeroSerie.isNullOrBlank()) {
                                                Text(
                                                    "Serie: ${d.vehicle?.numeroSerie}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (!d.vehicle?.notas.isNullOrBlank()) {
                                                Text(
                                                    d.vehicle?.notas ?: "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Ingreso: ${Formatters.formatDateTime(d.record.checkInMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = onClearResult,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Cerrar")
                                        }
                                        Button(
                                            onClick = {
                                                onReleaseByGuard(
                                                    d.record.id,
                                                    "Retiro verificado mediante escaneo de guardia"
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Validar retiro")
                                        }
                                    }
                                }
                            }
                        }

                        is GuardVerifyResult.EmptySpot -> {
                            UbbSectionCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Puesto #${verifyResult.spotNumber} libre",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StatusSuccess
                                    )
                                    Text(
                                        text = "${verifyResult.rack.nombre} (${verifyResult.rack.zona}) no registra vehículo activo.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        is GuardVerifyResult.InvalidQr -> {
                            UbbSectionCard {
                                Text(
                                    text = verifyResult.reason,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class IncidentFilter(val label: String) {
    OPEN("Abiertas"),
    RESOLVED("Resueltas"),
    ALL("Todas")
}

@Composable
fun GuardIncidentsScreen(
    incidents: List<IncidentDetail>,
    racks: List<RackAvailability>,
    prefillRackId: Long?,
    prefillSpotNumber: Int?,
    prefillRecordId: Long?,
    onClearPrefill: () -> Unit,
    onCreateIncident: (
        rackId: Long,
        spotNumber: Int?,
        recordId: Long?,
        tipo: String,
        descripcion: String,
        severity: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onToggleResolved: (IncidentEntity) -> Unit
) {
    var filter by remember { mutableStateOf(IncidentFilter.OPEN) }
    var showCreateDialog by remember(prefillRackId) { mutableStateOf(prefillRackId != null) }

    val filtered = remember(incidents, filter) {
        when (filter) {
            IncidentFilter.OPEN -> incidents.filter { !it.incident.resolved }
            IncidentFilter.RESOLVED -> incidents.filter { it.incident.resolved }
            IncidentFilter.ALL -> incidents
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            UbbTopBar(title = "Incidencias")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nueva incidencia")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IncidentFilter.entries.forEach { item ->
                        FilterChip(
                            selected = filter == item,
                            onClick = { filter = item },
                            label = { Text(item.label) }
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
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = null,
                                tint = StatusSuccess,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Sin incidencias en esta categoría",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.incident.id }) { item ->
                    IncidentCard(
                        detail = item,
                        onToggleResolved = { onToggleResolved(item.incident) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }
    }

    if (showCreateDialog && racks.isNotEmpty()) {
        CreateIncidentDialog(
            racks = racks,
            initialRackId = prefillRackId ?: racks.first().rack.id,
            initialSpot = prefillSpotNumber,
            onDismiss = {
                showCreateDialog = false
                onClearPrefill()
            },
            onSubmit = { rackId, spot, tipo, desc, severity, onErr ->
                onCreateIncident(
                    rackId, spot, prefillRecordId, tipo, desc, severity,
                    {
                        showCreateDialog = false
                        onClearPrefill()
                    },
                    onErr
                )
            }
        )
    }
}

@Composable
private fun IncidentCard(
    detail: IncidentDetail,
    onToggleResolved: () -> Unit
) {
    val inc = detail.incident
    val (fg, bg) = when {
        inc.resolved -> StatusSuccess to StatusSuccessSurface
        inc.severity.equals("ALTA", ignoreCase = true) -> StatusDanger to StatusDangerSurface
        inc.severity.equals("MEDIA", ignoreCase = true) -> StatusWarning to StatusWarningSurface
        else -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
    }

    UbbSectionCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = inc.tipo,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    UbbStatusTag(
                        text = if (inc.resolved) "Resuelta" else inc.severity,
                        contentColor = fg,
                        containerColor = bg
                    )
                }

                Text(
                    text = buildString {
                        append(detail.rack?.nombre ?: "Campus UBB")
                        if (inc.spotNumber != null) append(" · Puesto #${inc.spotNumber}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = inc.descripcion,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${inc.reporterName} · ${Formatters.formatDateTime(inc.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onToggleResolved) {
                    Text(if (inc.resolved) "Reabrir" else "Resolver")
                }
            }
        }
    }
}

@Composable
private fun CreateIncidentDialog(
    racks: List<RackAvailability>,
    initialRackId: Long,
    initialSpot: Int?,
    onDismiss: () -> Unit,
    onSubmit: (
        rackId: Long,
        spot: Int?,
        tipo: String,
        desc: String,
        severity: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    var selectedRackId by remember { mutableLongStateOf(initialRackId) }
    var spotText by remember { mutableStateOf(initialSpot?.toString() ?: "") }
    var tipo by remember { mutableStateOf("Candado mal asegurado") }
    var descripcion by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("MEDIA") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickTypes = listOf("Candado mal asegurado", "Fuera de horario", "Daño en bicicletero", "Seguridad")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar incidencia") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Bicicletero:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(racks, key = { it.rack.id }) { item ->
                        FilterChip(
                            selected = selectedRackId == item.rack.id,
                            onClick = { selectedRackId = item.rack.id },
                            label = { Text(item.rack.codigo) }
                        )
                    }
                }

                Text("Tipo:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickTypes) { t ->
                        FilterChip(
                            selected = tipo == t,
                            onClick = { tipo = t; errorMsg = null },
                            label = { Text(t) }
                        )
                    }
                }

                OutlinedTextField(
                    value = spotText,
                    onValueChange = { spotText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Puesto # (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BAJA", "MEDIA", "ALTA").forEach { sev ->
                        FilterChip(
                            selected = severity == sev,
                            onClick = { severity = sev },
                            label = { Text(sev) }
                        )
                    }
                }

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it; errorMsg = null },
                    label = { Text("Descripción *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        selectedRackId,
                        spotText.toIntOrNull(),
                        tipo,
                        descripcion,
                        severity
                    ) { errorMsg = it }
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
