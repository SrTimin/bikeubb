package com.example.ubbbicicletas.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.data.local.GuardAlertStatus
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.repository.BikeUbbRepository
import com.example.ubbbicicletas.data.repository.GuardAlertDetail
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.ui.theme.StatusDanger
import com.example.ubbbicicletas.ui.theme.StatusDangerSurface
import com.example.ubbbicicletas.ui.theme.StatusSuccess
import com.example.ubbbicicletas.ui.theme.StatusSuccessSurface
import com.example.ubbbicicletas.ui.theme.StatusWarning
import com.example.ubbbicicletas.ui.theme.StatusWarningSurface
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbSky
import com.example.ubbbicicletas.ui.theme.UbbSkySoft
import com.example.ubbbicicletas.ui.util.Formatters

@Composable
fun CallGuardDialog(
    racks: List<RackAvailability>,
    guards: List<UserEntity>,
    initialRackId: Long?,
    initialSpotNumber: Int?,
    onDismiss: () -> Unit,
    onSubmit: (
        rackId: Long,
        spotNumber: Int?,
        reason: String,
        note: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    val defaultRackId = initialRackId ?: racks.firstOrNull()?.rack?.id ?: 1L
    var selectedRackId by remember(defaultRackId) { mutableLongStateOf(defaultRackId) }
    var selectedReason by remember { mutableStateOf("Asistencia en bicicletero") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val reasons = remember {
        listOf(
            "Asistencia en bicicletero",
            "Candado atascado",
            "Situación sospechosa",
            "Problema con QR / retiro"
        )
    }

    val selectedRack = remember(racks, selectedRackId) {
        racks.firstOrNull { it.rack.id == selectedRackId }?.rack
    }
    val nearestPreview = remember(guards, selectedRack) {
        selectedRack?.let { BikeUbbRepository.findNearestGuard(guards, it) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = StatusDanger
            )
        },
        title = { Text("Llamar a un guardia", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Selecciona el bicicletero. Se activará una alarma en el teléfono del guardia más cercano.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Bicicletero:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(racks, key = { it.rack.id }) { item ->
                        FilterChip(
                            selected = selectedRackId == item.rack.id,
                            onClick = {
                                selectedRackId = item.rack.id
                                errorMsg = null
                            },
                            label = { Text(item.rack.codigo) }
                        )
                    }
                }

                if (selectedRack != null) {
                    Text(
                        text = "${selectedRack.nombre} · ${selectedRack.zona}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (nearestPreview != null) {
                    val (guard, distMeters) = nearestPreview
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = UbbSkySoft,
                        border = BorderStroke(1.dp, UbbSky.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = UbbNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guardia más cercano: ${guard.nombre}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = UbbNavy
                                )
                                Text(
                                    text = "${guard.guardZone.ifBlank { "Ronda Campus" }} · ~$distMeters m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text("Motivo:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reasons) { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Detalle adicional (opcional)") },
                    placeholder = { Text("Ej. Estoy junto al acceso norte...") },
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
                    val spot = if (selectedRackId == initialRackId) initialSpotNumber else null
                    onSubmit(selectedRackId, spot, selectedReason, note) { err -> errorMsg = err }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusDanger,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Enviar alarma", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun StudentActiveGuardAlertCard(
    detail: GuardAlertDetail,
    onCancel: () -> Unit,
    onMarkResolved: () -> Unit
) {
    val isEnRoute = detail.alert.alertStatus == GuardAlertStatus.EN_ROUTE
    val accentColor = if (isEnRoute) StatusSuccess else StatusWarning
    val containerColor = if (isEnRoute) StatusSuccessSurface else StatusWarningSurface
    val tagText = if (isEnRoute) "GUARDIA EN CAMINO" else "ALARMA ENVIADA"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UbbStatusTag(
                        text = tagText,
                        contentColor = accentColor,
                        containerColor = Color.White
                    )
                    Text(
                        text = Formatters.formatTimeOnly(detail.alert.createdAtMillis) + " hrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = detail.rack?.nombre ?: "Bicicletero UBB",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildString {
                        append("Guardia asignado: ${detail.guard?.nombre ?: "Guardia UBB"}")
                        append(" (~${detail.alert.distanceMeters} m)")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!detail.guard?.guardZone.isNullOrBlank()) {
                    Text(
                        text = "Sector: ${detail.guard?.guardZone} · ${detail.alert.reason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isEnRoute) {
                    Button(
                        onClick = onMarkResolved,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                    ) {
                        Text("Ya fui atendido", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = accentColor
                        )
                    ) {
                        Text("Cancelar llamado", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun GuardIncomingAlarmDialog(
    detail: GuardAlertDetail,
    isMuted: Boolean,
    onAcknowledge: () -> Unit,
    onSilence: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "alarm_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    AlertDialog(
        onDismissRequest = onSilence,
        containerColor = Color.White,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(StatusDanger.copy(alpha = pulseAlpha * 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = StatusDanger.copy(alpha = pulseAlpha),
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "¡ALARMA DE BICICLETERO!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatusDanger
                )
                UbbStatusTag(
                    text = "GUARDIA MÁS CERCANO · ~${detail.alert.distanceMeters} m",
                    contentColor = StatusDanger,
                    containerColor = StatusDangerSurface
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = StatusDangerSurface,
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = StatusDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = buildString {
                                    append(detail.rack?.nombre ?: "Bicicletero UBB")
                                    if (detail.alert.spotNumber != null) append(" · Puesto #${detail.alert.spotNumber}")
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusDanger
                            )
                        }
                        if (!detail.rack?.zona.isNullOrBlank()) {
                            Text(
                                text = detail.rack?.zona ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PersonOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = detail.student?.nombre ?: "Estudiante UBB",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${detail.student?.carrera ?: ""} · ${detail.student?.telefono ?: ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Motivo: ${detail.alert.reason}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (detail.alert.note.isNotBlank()) {
                    Text(
                        text = "Detalle: ${detail.alert.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAcknowledge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusDanger,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.DirectionsRun, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Acudir ahora", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onSilence) {
                Icon(Icons.Rounded.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isMuted) "Cerrar" else "Silenciar")
            }
        }
    )
}

@Composable
fun GuardDispatchAlertCard(
    detail: GuardAlertDetail,
    isMuted: Boolean,
    onAcknowledge: () -> Unit,
    onSilence: () -> Unit,
    onResolve: () -> Unit
) {
    val isPending = detail.alert.alertStatus == GuardAlertStatus.PENDING
    val accent = if (isPending) StatusDanger else StatusSuccess
    val bg = if (isPending) StatusDangerSurface else StatusSuccessSurface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(if (isPending) 1.5.dp else 1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UbbStatusTag(
                        text = if (isPending) "ALARMA ACTIVA · ~${detail.alert.distanceMeters} m" else "EN CAMINO · ~${detail.alert.distanceMeters} m",
                        contentColor = accent,
                        containerColor = Color.White
                    )
                    Text(
                        text = Formatters.formatTimeOnly(detail.alert.createdAtMillis) + " hrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = buildString {
                        append(detail.rack?.nombre ?: "Bicicletero UBB")
                        if (detail.alert.spotNumber != null) append(" · Puesto #${detail.alert.spotNumber}")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${detail.student?.nombre ?: "Estudiante"} · ${detail.alert.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )

                if (detail.alert.note.isNotBlank()) {
                    Text(
                        text = detail.alert.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!detail.student?.telefono.isNullOrBlank()) {
                    Text(
                        text = "Tel: ${detail.student?.telefono}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isPending) {
                        if (!isMuted) {
                            OutlinedButton(
                                onClick = onSilence,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = StatusDanger
                                ),
                                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Rounded.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Silenciar", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Button(
                            onClick = onAcknowledge,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusDanger,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Acudir ahora", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onResolve,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusSuccess,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Marcar como atendida", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
