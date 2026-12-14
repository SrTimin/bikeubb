package com.example.ubbbicicletas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ElectricScooter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ubbbicicletas.data.local.VehicleEntity
import com.example.ubbbicicletas.data.local.VehicleType
import com.example.ubbbicicletas.ui.components.UbbSectionCard
import com.example.ubbbicicletas.ui.components.UbbStatusTag
import com.example.ubbbicicletas.ui.components.UbbTopBar
import com.example.ubbbicicletas.ui.components.VehicleColorDot

@Composable
fun VehiclesScreen(
    vehicles: List<VehicleEntity>,
    onSaveVehicle: (
        id: Long,
        tipo: VehicleType,
        marca: String,
        modelo: String,
        color: String,
        numeroSerie: String,
        notas: String,
        esPrincipal: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onSetPrimary: (Long) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit
) {
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var deletingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            UbbTopBar(title = "Mis vehículos")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingVehicle = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Agregar vehículo")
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
            if (vehicles.isEmpty()) {
                item {
                    UbbSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsBike,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Sin vehículos registrados",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Usa el botón + para registrar tu bicicleta o scooter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(vehicles, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onSetPrimary = { onSetPrimary(vehicle.id) },
                        onEdit = {
                            editingVehicle = vehicle
                            showFormDialog = true
                        },
                        onDelete = { deletingVehicle = vehicle }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }
    }

    if (showFormDialog) {
        VehicleFormDialog(
            initial = editingVehicle,
            onDismiss = { showFormDialog = false },
            onSubmit = { tipo, marca, modelo, color, serie, notas, esPrincipal, onErr ->
                onSaveVehicle(
                    editingVehicle?.id ?: 0L,
                    tipo, marca, modelo, color, serie, notas, esPrincipal,
                    { showFormDialog = false },
                    onErr
                )
            }
        )
    }

    if (deletingVehicle != null) {
        val target = deletingVehicle!!
        AlertDialog(
            onDismissRequest = { deletingVehicle = null },
            title = { Text("Eliminar vehículo") },
            text = { Text("¿Deseas eliminar ${target.displayName} de tu cuenta?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingVehicle = null
                        onDeleteVehicle(target)
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingVehicle = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun VehicleCard(
    vehicle: VehicleEntity,
    onSetPrimary: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (vehicle.vehicleType == VehicleType.SCOOTER) {
                                Icons.Rounded.ElectricScooter
                            } else {
                                Icons.AutoMirrored.Rounded.DirectionsBike
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = vehicle.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (vehicle.esPrincipal) {
                        UbbStatusTag(
                            text = "Principal",
                            contentColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    VehicleColorDot(colorName = vehicle.color)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${vehicle.vehicleType.label} · ${vehicle.color}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (vehicle.numeroSerie.isNotBlank()) {
                    Text(
                        text = "Serie: ${vehicle.numeroSerie}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (vehicle.notas.isNotBlank()) {
                    Text(
                        text = vehicle.notas,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!vehicle.esPrincipal) {
                    TextButton(onClick = onSetPrimary) {
                        Text("Definir como principal")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleFormDialog(
    initial: VehicleEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        tipo: VehicleType,
        marca: String,
        modelo: String,
        color: String,
        numeroSerie: String,
        notas: String,
        esPrincipal: Boolean,
        onError: (String) -> Unit
    ) -> Unit
) {
    var tipo by remember { mutableStateOf(initial?.vehicleType ?: VehicleType.BICICLETA) }
    var marca by remember { mutableStateOf(initial?.marca ?: "") }
    var modelo by remember { mutableStateOf(initial?.modelo ?: "") }
    var color by remember { mutableStateOf(initial?.color ?: "") }
    var serie by remember { mutableStateOf(initial?.numeroSerie ?: "") }
    var notas by remember { mutableStateOf(initial?.notas ?: "") }
    var esPrincipal by remember { mutableStateOf(initial?.esPrincipal ?: false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo vehículo" else "Editar vehículo") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VehicleType.entries.forEach { item ->
                        FilterChip(
                            selected = tipo == item,
                            onClick = { tipo = item },
                            label = { Text(item.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it; errorMsg = null },
                    label = { Text("Marca *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = modelo,
                    onValueChange = { modelo = it; errorMsg = null },
                    label = { Text("Modelo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it; errorMsg = null },
                    label = { Text("Color *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serie,
                    onValueChange = { serie = it },
                    label = { Text("N° de serie / marco") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Señas particulares / candado") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = esPrincipal, onCheckedChange = { esPrincipal = it })
                    Text("Usar como vehículo principal", style = MaterialTheme.typography.bodySmall)
                }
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
                    onSubmit(tipo, marca, modelo, color, serie, notas, esPrincipal) { errorMsg = it }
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
