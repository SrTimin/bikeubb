package com.example.ubbbicicletas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ubbbicicletas.data.local.IncidentEntity
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.local.UserRole
import com.example.ubbbicicletas.data.local.VehicleEntity
import com.example.ubbbicicletas.data.local.VehicleType
import com.example.ubbbicicletas.data.repository.BikeUbbRepository
import com.example.ubbbicicletas.data.repository.GuardAlertDetail
import com.example.ubbbicicletas.data.repository.GuardVerifyResult
import com.example.ubbbicicletas.data.repository.IncidentDetail
import com.example.ubbbicicletas.data.repository.ParkingRecordDetail
import com.example.ubbbicicletas.data.repository.QrActionResult
import com.example.ubbbicicletas.data.repository.RackAvailability
import com.example.ubbbicicletas.data.repository.StudentStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BikeUbbViewModel(
    private val repository: BikeUbbRepository
) : ViewModel() {

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userVehicles: StateFlow<List<VehicleEntity>> = repository.observeVehiclesForCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userRecords: StateFlow<List<ParkingRecordDetail>> = repository.observeRecordsForCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userActiveRecord: StateFlow<ParkingRecordDetail?> = repository.observeActiveRecordForCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val userStats: StateFlow<StudentStats> = repository.observeStatsForCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentStats())

    val rackAvailabilities: StateFlow<List<RackAvailability>> = repository.rackAvailabilities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allActiveRecords: StateFlow<List<ParkingRecordDetail>> = repository.activeRecordDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allIncidents: StateFlow<List<IncidentDetail>> = repository.allIncidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allGuards: StateFlow<List<UserEntity>> = repository.allGuards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allGuardAlerts: StateFlow<List<GuardAlertDetail>> = repository.allGuardAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val studentActiveGuardAlert: StateFlow<GuardAlertDetail?> = repository.observeActiveAlertForCurrentStudent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val guardActiveAlerts: StateFlow<List<GuardAlertDetail>> = repository.observeActiveAlertsForCurrentGuard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _pendingQrResult = MutableStateFlow<QrActionResult?>(null)
    val pendingQrResult: StateFlow<QrActionResult?> = _pendingQrResult.asStateFlow()

    private val _guardVerifyResult = MutableStateFlow<GuardVerifyResult?>(null)
    val guardVerifyResult: StateFlow<GuardVerifyResult?> = _guardVerifyResult.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.initialize()
            _isInitialized.value = true
        }
    }

    fun loginAsDemoRole(role: UserRole) {
        viewModelScope.launch {
            val user = repository.loginAsDemoRole(role)
            if (user != null) {
                _snackbarMessages.tryEmit("Bienvenido, ${user.nombre}")
            }
        }
    }

    fun loginByEmail(email: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.loginByEmail(email)
                .onSuccess { _snackbarMessages.tryEmit("Sesión iniciada como ${it.nombre}") }
                .onFailure { onError(it.message ?: "Error al iniciar sesión") }
        }
    }

    fun registerStudent(
        nombre: String,
        rut: String,
        carrera: String,
        anioIngreso: String,
        telefono: String,
        correoInstitucional: String,
        correoPersonal: String,
        campus: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.registerStudent(
                nombre = nombre,
                rut = rut,
                carrera = carrera,
                anioIngreso = anioIngreso,
                telefono = telefono,
                correoInstitucional = correoInstitucional,
                correoPersonal = correoPersonal,
                campus = campus
            )
                .onSuccess {
                    _snackbarMessages.tryEmit("Cuenta creada. ¡Bienvenido a BikeUBB!")
                    onSuccess()
                }
                .onFailure { onError(it.message ?: "No se pudo crear la cuenta") }
        }
    }

    fun updateProfile(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUserProfile(user)
            _snackbarMessages.tryEmit("Perfil actualizado")
        }
    }

    fun logout() {
        _pendingQrResult.value = null
        _guardVerifyResult.value = null
        repository.logout()
    }

    // Vehicles
    fun saveVehicle(
        id: Long = 0L,
        tipo: VehicleType,
        marca: String,
        modelo: String,
        color: String,
        numeroSerie: String,
        notas: String,
        esPrincipal: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.saveVehicle(
                id = id,
                userId = userId,
                tipo = tipo,
                marca = marca,
                modelo = modelo,
                color = color,
                numeroSerie = numeroSerie,
                notas = notas,
                esPrincipal = esPrincipal
            )
                .onSuccess {
                    _snackbarMessages.tryEmit(if (id == 0L) "Vehículo agregado" else "Vehículo actualizado")
                    onSuccess()
                }
                .onFailure { onError(it.message ?: "Error al guardar vehículo") }
        }
    }

    fun setPrimaryVehicle(vehicleId: Long) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.setPrimaryVehicle(userId, vehicleId)
            _snackbarMessages.tryEmit("Vehículo principal actualizado")
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
                .onSuccess { _snackbarMessages.tryEmit("Vehículo eliminado") }
                .onFailure { _snackbarMessages.tryEmit(it.message ?: "No se pudo eliminar") }
        }
    }

    // Student QR Flow
    fun handleStudentQrScan(rawContent: String) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            _pendingQrResult.value = repository.evaluateStudentQrScan(userId, rawContent)
        }
    }

    fun dismissQrResult() {
        _pendingQrResult.value = null
    }

    fun confirmCheckIn(vehicleId: Long, rackId: Long, spotNumber: Int, qrCode: String) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.confirmCheckIn(userId, vehicleId, rackId, spotNumber, qrCode)
                .onSuccess {
                    _pendingQrResult.value = null
                    _snackbarMessages.tryEmit("Estacionamiento #$spotNumber registrado con éxito")
                }
                .onFailure {
                    _pendingQrResult.value = null
                    _snackbarMessages.tryEmit(it.message ?: "No se pudo registrar")
                }
        }
    }

    fun checkOutCurrentRecord(recordId: Long, byGuard: Boolean = false, guardNote: String = "") {
        viewModelScope.launch {
            repository.checkOutRecord(recordId, byGuard = byGuard, guardNote = guardNote)
                .onSuccess {
                    _pendingQrResult.value = null
                    _guardVerifyResult.value = null
                    _snackbarMessages.tryEmit(
                        if (byGuard) "Retiro validado por guardia" else "Vehículo retirado correctamente"
                    )
                }
                .onFailure {
                    _snackbarMessages.tryEmit(it.message ?: "Error al retirar vehículo")
                }
        }
    }

    // Guard Flow
    fun verifyQrAsGuard(rawContent: String) {
        viewModelScope.launch {
            _guardVerifyResult.value = repository.verifyQrAsGuard(rawContent)
        }
    }

    fun clearGuardVerifyResult() {
        _guardVerifyResult.value = null
    }

    fun createIncident(
        rackId: Long,
        spotNumber: Int?,
        recordId: Long?,
        tipo: String,
        descripcion: String,
        severity: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val reporter = currentUser.value?.let { "${it.nombre} (Guardia)" } ?: "Guardia UBB"
        viewModelScope.launch {
            repository.createIncident(
                rackId = rackId,
                spotNumber = spotNumber,
                recordId = recordId,
                reporterName = reporter,
                tipo = tipo,
                descripcion = descripcion,
                severity = severity
            )
                .onSuccess {
                    _snackbarMessages.tryEmit("Incidencia registrada")
                    onSuccess()
                }
                .onFailure { onError(it.message ?: "Error al crear incidencia") }
        }
    }

    fun toggleIncidentResolved(incident: IncidentEntity) {
        viewModelScope.launch {
            repository.toggleIncidentResolved(incident)
            _snackbarMessages.tryEmit(
                if (!incident.resolved) "Incidencia marcada como resuelta" else "Incidencia reabierta"
            )
        }
    }

    // Guard Alert / Proximity Dispatch Flow
    fun callNearestGuard(
        rackId: Long,
        spotNumber: Int?,
        reason: String,
        note: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val studentId = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.callNearestGuard(
                studentId = studentId,
                rackId = rackId,
                spotNumber = spotNumber,
                reason = reason,
                note = note
            )
                .onSuccess { detail ->
                    val guardName = detail.guard?.nombre ?: "Guardia UBB"
                    _snackbarMessages.tryEmit(
                        "Alarma enviada a $guardName (guardia más cercano, ~${detail.alert.distanceMeters} m)"
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    val msg = err.message ?: "No se pudo enviar el llamado"
                    onError(msg)
                    _snackbarMessages.tryEmit(msg)
                }
        }
    }

    fun acknowledgeGuardAlert(alertId: Long) {
        viewModelScope.launch {
            repository.acknowledgeGuardAlert(alertId)
                .onSuccess { _snackbarMessages.tryEmit("Alarma confirmada · En camino al bicicletero") }
                .onFailure { _snackbarMessages.tryEmit(it.message ?: "Error al confirmar alarma") }
        }
    }

    fun resolveGuardAlert(alertId: Long) {
        viewModelScope.launch {
            repository.resolveGuardAlert(alertId)
                .onSuccess { _snackbarMessages.tryEmit("Llamado marcado como atendido") }
                .onFailure { _snackbarMessages.tryEmit(it.message ?: "Error al cerrar llamado") }
        }
    }

    fun cancelGuardAlert(alertId: Long) {
        viewModelScope.launch {
            repository.cancelGuardAlert(alertId)
                .onSuccess { _snackbarMessages.tryEmit("Llamado al guardia cancelado") }
                .onFailure { _snackbarMessages.tryEmit(it.message ?: "Error al cancelar llamado") }
        }
    }

    fun switchGuardProfile(guardId: Long) {
        viewModelScope.launch {
            val guard = repository.switchToGuardById(guardId)
            if (guard != null) {
                _snackbarMessages.tryEmit("Turno activo: ${guard.nombre}")
            }
        }
    }

    companion object {
        fun factory(repository: BikeUbbRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BikeUbbViewModel(repository) as T
                }
            }
    }
}
