package com.example.ubbbicicletas.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ElectricScooter
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.CaptureActivityPortrait
import com.example.ubbbicicletas.data.local.VehicleEntity
import com.example.ubbbicicletas.data.local.VehicleType
import com.example.ubbbicicletas.data.repository.QrActionResult
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbSectionLabel
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.util.Formatters
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun QrScannerScreen(
    racks: List<RackAvailability>,
    vehicles: List<VehicleEntity>,
    pendingQrResult: QrActionResult?,
    onScanCode: (String) -> Unit,
    onDismissResult: () -> Unit,
    onConfirmCheckIn: (vehicleId: Long, rackId: Long, spotNumber: Int, qrCode: String) -> Unit,
    onConfirmCheckOut: (recordId: Long) -> Unit,
    onGoToVehicles: () -> Unit
) {
    var selectedRackIndex by remember { mutableIntStateOf(0) }
    val selectedRack = racks.getOrNull(selectedRackIndex)
    val suggestedFreeSpot = remember(selectedRack) {
        selectedRack?.spotRange?.firstOrNull { !selectedRack.occupiedSpots.containsKey(it) }
            ?: selectedRack?.rack?.spotStartNumber ?: 1
    }
    var manualCode by remember(suggestedFreeSpot) {
        mutableStateOf("UBB-BICI-Estacionamiento:$suggestedFreeSpot")
    }
    val qrBitmap = remember(manualCode) { Formatters.generateQrBitmap(manualCode, 300) }

    val qrLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        val contents = result.contents
        if (!contents.isNullOrBlank()) {
            onScanCode(contents)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UbbTopBar(title = "Control QR")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(text = "Escaneo con cámara")
                    UbbSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Apunta la cámara al código QR ubicado en el puesto del bicicletero UBB.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    val options = ScanOptions().apply {
                                        setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                        setPrompt("Escanea el código QR del estacionamiento")
                                        setCameraId(0)
                                        setBeepEnabled(false)
                                        setOrientationLocked(true)
                                        setCaptureActivity(CaptureActivityPortrait::class.java)
                                    }
                                    qrLauncher.launch(options)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Abrir escáner", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbbSectionLabel(text = "Ingreso manual / Prueba sin cámara")
                    UbbSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (racks.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(racks.indices.toList()) { idx ->
                                        val item = racks[idx]
                                        FilterChip(
                                            selected = selectedRackIndex == idx,
                                            onClick = { selectedRackIndex = idx },
                                            label = { Text("${item.rack.codigo} (${item.availableCount})") }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = manualCode,
                                onValueChange = { manualCode = it },
                                label = { Text("Código del puesto") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            if (qrBitmap != null) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Image(
                                                bitmap = qrBitmap.asImageBitmap(),
                                                contentDescription = "Código QR",
                                                modifier = Modifier.size(148.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = manualCode,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.Monospace
                                                ),
                                                color = Color(0xFF111827)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { onScanCode(manualCode) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Validar código", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    when (pendingQrResult) {
        is QrActionResult.ReadyToPark -> {
            val defaultVehicleId = vehicles.firstOrNull { it.esPrincipal }?.id ?: vehicles.firstOrNull()?.id ?: -1L
            var chosenVehicleId by remember(pendingQrResult) { mutableLongStateOf(defaultVehicleId) }

            AlertDialog(
                onDismissRequest = onDismissResult,
                title = { Text("Confirmar ingreso") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${pendingQrResult.rack.nombre} · Puesto #${pendingQrResult.spotNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Vehículo a estacionar:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        vehicles.forEach { vehicle ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = chosenVehicleId == vehicle.id,
                                    onClick = { chosenVehicleId = vehicle.id }
                                )
                                Icon(
                                    imageVector = if (vehicle.vehicleType == VehicleType.SCOOTER) {
                                        Icons.Rounded.ElectricScooter
                                    } else {
                                        Icons.AutoMirrored.Rounded.DirectionsBike
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(vehicle.displayName, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        vehicle.color,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = chosenVehicleId > 0L,
                        onClick = {
                            onConfirmCheckIn(
                                chosenVehicleId,
                                pendingQrResult.rack.id,
                                pendingQrResult.spotNumber,
                                pendingQrResult.qrCode
                            )
                        }
                    ) {
                        Text("Registrar ingreso")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissResult) { Text("Cancelar") }
                }
            )
        }

        is QrActionResult.AlreadyParked -> {
            AlertDialog(
                onDismissRequest = onDismissResult,
                title = { Text("Registro activo encontrado") },
                text = {
                    Text(
                        "Tu ${pendingQrResult.activeRecord.vehicle?.displayName ?: "vehículo"} figura estacionado en " +
                            "${pendingQrResult.activeRecord.rack?.nombre ?: "Campus UBB"} " +
                            "(Puesto #${pendingQrResult.activeRecord.record.spotNumber}). ¿Deseas registrar la salida?"
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirmCheckOut(pendingQrResult.activeRecord.record.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Registrar salida")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissResult) { Text("Cancelar") }
                }
            )
        }

        is QrActionResult.SpotOccupiedByOther -> {
            AlertDialog(
                onDismissRequest = onDismissResult,
                icon = { Icon(Icons.Rounded.Warning, contentDescription = null) },
                title = { Text("Puesto ocupado") },
                text = {
                    Text(
                        "El puesto #${pendingQrResult.spotNumber} (${pendingQrResult.rack.nombre}) está ocupado desde las " +
                            "${Formatters.formatTimeOnly(pendingQrResult.occupiedSinceMillis)} hrs."
                    )
                },
                confirmButton = {
                    Button(onClick = onDismissResult) { Text("Entendido") }
                }
            )
        }

        is QrActionResult.NoVehiclesRegistered -> {
            AlertDialog(
                onDismissRequest = onDismissResult,
                title = { Text("Sin vehículo registrado") },
                text = {
                    Text("Debes registrar al menos una bicicleta o scooter antes de estacionar.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDismissResult()
                            onGoToVehicles()
                        }
                    ) {
                        Text("Ir a Mis vehículos")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissResult) { Text("Cerrar") }
                }
            )
        }

        is QrActionResult.InvalidQr -> {
            AlertDialog(
                onDismissRequest = onDismissResult,
                icon = { Icon(Icons.Rounded.Warning, contentDescription = null) },
                title = { Text("Código no válido") },
                text = {
                    Text("Código leído: \"${pendingQrResult.rawContent}\"\n\n${pendingQrResult.reason}")
                },
                confirmButton = {
                    Button(onClick = onDismissResult) { Text("Aceptar") }
                }
            )
        }

        null -> Unit
    }
}
