package com.example.ubbbicicletas.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ElectricScooter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ubbbicicletas.R
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.local.VehicleEntity
import com.example.ubbbicicletas.data.local.VehicleType
import com.example.ubbbicicletas.data.repository.GuardAlertDetail
import com.example.ubbbicicletas.data.repository.ParkingRecordDetail
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.data.repository.StudentStats
import com.example.ubbbicicletas.ui.components.CallGuardDialog
import com.example.ubbbicicletas.ui.components.StudentActiveGuardAlertCard
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbSectionLabel
import com.example.ubbbicicletas.ui.components.UbbStatusTag
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.components.VehicleColorDot
import com.example.ubbbicicletas.ui.theme.StatusDanger
import com.example.ubbbicicletas.ui.theme.StatusDangerSurface
import com.example.ubbbicicletas.ui.theme.StatusSuccess
import com.example.ubbbicicletas.ui.theme.StatusSuccessSurface
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbNavyDeep
import com.example.ubbbicicletas.ui.theme.UbbSky
import com.example.ubbbicicletas.ui.theme.UbbSkySoft
import com.example.ubbbicicletas.ui.util.Formatters
import kotlinx.coroutines.delay

@Composable
fun StudentHomeScreen(
    user: UserEntity,
    activeRecord: ParkingRecordDetail?,
    vehicles: List<VehicleEntity>,
    racks: List<RackAvailability>,
    guards: List<UserEntity>,
    activeGuardAlert: GuardAlertDetail?,
    stats: StudentStats,
    onSwitchToGuardDemo: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenVehicles: () -> Unit,
    onOpenCampusMap: () -> Unit,
    onCheckOut: (Long) -> Unit,
    onCallGuard: (
        rackId: Long,
        spotNumber: Int?,
        reason: String,
        note: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onCancelGuardAlert: (Long) -> Unit,
    onResolveGuardAlert: (Long) -> Unit,
    onUpdateProfile: (UserEntity) -> Unit,
    onLogout: () -> Unit
) {
    var showRetireConfirm by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showCallGuardDialog by remember { mutableStateOf(false) }

    val totalAvailable = remember(racks) { racks.sumOf { it.availableCount } }
    val totalCapacity = remember(racks) { racks.sumOf { it.rack.capacidadTotal } }
    val primaryVehicle = remember(vehicles) { vehicles.firstOrNull { it.esPrincipal } ?: vehicles.firstOrNull() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(
            title = "BikeUBB"
        ) {
            IconButton(
                onClick = onSwitchToGuardDemo,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = "Vista Guardia",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onLogout,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Cerrar sesión",
                    tint = Color.White
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Credencial Digital BikeUBB (azul sólido institucional, sin degradados)
            item {
                StudentCredentialCard(user = user)
            }

            // Estado del estacionamiento (superficie tintada para destacar del resto)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(text = "Estacionamiento")
                    if (activeRecord != null) {
                        ActiveParkingCard(
                            detail = activeRecord,
                            onRetireClick = { showRetireConfirm = true }
                        )
                    } else {
                        IdleParkingCard(
                            primaryVehicle = primaryVehicle,
                            onScanQrClick = onOpenQrScanner
                        )
                    }
                }
            }

            // Asistencia de guardia en bicicletero (despacho al guardia más cercano)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(text = "Asistencia de guardia")
                    if (activeGuardAlert != null) {
                        StudentActiveGuardAlertCard(
                            detail = activeGuardAlert,
                            onCancel = { onCancelGuardAlert(activeGuardAlert.alert.id) },
                            onMarkResolved = { onResolveGuardAlert(activeGuardAlert.alert.id) }
                        )
                    } else {
                        UbbSectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(StatusDangerSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = StatusDanger,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "¿Necesitas un guardia?",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Envía una alarma al guardia más cercano al bicicletero.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showCallGuardDialog = true },
                                    enabled = racks.isNotEmpty(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.65f)),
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
                                    Text("Llamar a un guardia", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Resumen compacto en una sola fila con divisores
            item {
                UbbSectionCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 14.dp)
                    ) {
                        CompactMetricCell(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenCampusMap),
                            value = "$totalAvailable/$totalCapacity",
                            label = "Cupos libres",
                            valueColor = MaterialTheme.colorScheme.primary
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        CompactMetricCell(
                            modifier = Modifier.weight(1f),
                            value = "${stats.totalTrips}",
                            label = "Registros"
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        CompactMetricCell(
                            modifier = Modifier.weight(1f),
                            value = Formatters.formatTotalHours(stats.totalDurationMinutes),
                            label = "Tiempo total"
                        )
                    }
                }
            }

            // Mi vehículo principal con muestra de color real
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(
                        text = "Vehículo registrado (${vehicles.size})",
                        trailing = {
                            Text(
                                text = "Gestionar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable(onClick = onOpenVehicles)
                            )
                        }
                    )
                    UbbSectionCard(onClick = onOpenVehicles) {
                        if (primaryVehicle != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (primaryVehicle.vehicleType == VehicleType.SCOOTER) {
                                            Icons.Rounded.ElectricScooter
                                        } else {
                                            Icons.AutoMirrored.Rounded.DirectionsBike
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = primaryVehicle.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        VehicleColorDot(colorName = primaryVehicle.color)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = buildString {
                                                append("${primaryVehicle.color} · ${primaryVehicle.vehicleType.label}")
                                                if (primaryVehicle.numeroSerie.isNotBlank()) {
                                                    append(" · ${primaryVehicle.numeroSerie}")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Registrar bicicleta o scooter",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Datos de contacto
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(
                        text = "Datos de contacto",
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { showEditProfile = true }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Editar",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    )
                    UbbSectionCard {
                        InfoRowItem(label = "Teléfono", value = user.telefono)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRowItem(label = "Correo UBB", value = user.correoInstitucional)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRowItem(label = "Correo personal", value = user.correoPersonal)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showRetireConfirm && activeRecord != null) {
        AlertDialog(
            onDismissRequest = { showRetireConfirm = false },
            title = { Text("Registrar salida") },
            text = {
                Text(
                    "¿Confirmas el retiro de ${activeRecord.vehicle?.displayName ?: "tu vehículo"} " +
                        "del puesto #${activeRecord.record.spotNumber} (${activeRecord.rack?.nombre ?: "Campus UBB"})?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRetireConfirm = false
                        onCheckOut(activeRecord.record.id)
                    }
                ) {
                    Text("Confirmar salida")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRetireConfirm = false }) { Text("Cancelar") }
            }
        )
    }

    if (showEditProfile) {
        EditContactDialog(
            user = user,
            onDismiss = { showEditProfile = false },
            onSave = { updated ->
                showEditProfile = false
                onUpdateProfile(updated)
            }
        )
    }

    if (showCallGuardDialog && racks.isNotEmpty()) {
        CallGuardDialog(
            racks = racks,
            guards = guards,
            initialRackId = activeRecord?.record?.rackId ?: racks.first().rack.id,
            initialSpotNumber = activeRecord?.record?.spotNumber,
            onDismiss = { showCallGuardDialog = false },
            onSubmit = { rackId, spotNumber, reason, note, onErr ->
                onCallGuard(
                    rackId,
                    spotNumber,
                    reason,
                    note,
                    { showCallGuardDialog = false },
                    onErr
                )
            }
        )
    }
}

@Composable
private fun StudentCredentialCard(user: UserEntity) {
    val initials = user.nombre.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UbbNavy,
        border = BorderStroke(1.dp, UbbNavyDeep)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Marca de agua sutil con el emblema oficial BIKE UBB
            Icon(
                painter = painterResource(id = R.drawable.ic_bikeubb_foreground),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.08f),
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 26.dp, y = 30.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CREDENCIAL ESTUDIANTE · UBB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = UbbSky
                    )
                    Text(
                        text = "Ingreso ${user.anioIngreso}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.carrera,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RUT ${user.rut}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "Sede ${user.campus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveParkingCard(
    detail: ParkingRecordDetail,
    onRetireClick: () -> Unit
) {
    var elapsedMillis by remember(detail.record.id) {
        mutableLongStateOf(System.currentTimeMillis() - detail.record.checkInMillis)
    }
    LaunchedEffect(detail.record.id) {
        while (true) {
            elapsedMillis = System.currentTimeMillis() - detail.record.checkInMillis
            delay(1_000L)
        }
    }

    val cardBg = StatusSuccessSurface
    val statusFg = StatusSuccess

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = cardBg,
        border = BorderStroke(1.dp, statusFg.copy(alpha = 0.35f))
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(statusFg)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UbbStatusTag(
                        text = "ESTACIONADO · PUESTO #${detail.record.spotNumber}",
                        contentColor = statusFg,
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                    Text(
                        text = Formatters.formatStopwatch(elapsedMillis),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = statusFg
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = detail.rack?.nombre ?: "Bicicletero UBB",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${detail.vehicle?.displayName ?: "Vehículo"} · ${detail.vehicle?.color ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Ingreso a las ${Formatters.formatTimeOnly(detail.record.checkInMillis)} hrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onRetireClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Registrar salida", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun IdleParkingCard(
    primaryVehicle: VehicleEntity?,
    onScanQrClick: () -> Unit
) {
    UbbSectionCard(
        containerColor = UbbSkySoft,
        borderColor = UbbSky.copy(alpha = 0.32f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Sin vehículo estacionado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (primaryVehicle != null) {
                        "Listo con ${primaryVehicle.displayName} (${primaryVehicle.color})"
                    } else {
                        "Escanea el código QR de un bicicletero UBB para registrar ingreso."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onScanQrClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear código QR", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CompactMetricCell(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InfoRowItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EditContactDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (UserEntity) -> Unit
) {
    var telefono by remember { mutableStateOf(user.telefono) }
    var correoPersonal by remember { mutableStateOf(user.correoPersonal) }
    var carrera by remember { mutableStateOf(user.carrera) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar contacto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = carrera,
                    onValueChange = { carrera = it },
                    label = { Text("Carrera") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correoPersonal,
                    onValueChange = { correoPersonal = it },
                    label = { Text("Correo personal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        user.copy(
                            carrera = carrera.trim().ifBlank { user.carrera },
                            telefono = telefono.trim().ifBlank { user.telefono },
                            correoPersonal = correoPersonal.trim().ifBlank { user.correoPersonal }
                        )
                    )
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
