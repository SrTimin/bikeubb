package com.example.ubbbicicletas.data.repository

import com.example.ubbbicicletas.data.local.BikeRackEntity
import com.example.ubbbicicletas.data.local.BikeUbbDao
import com.example.ubbbicicletas.data.local.BikeUbbDatabase
import com.example.ubbbicicletas.data.local.GuardAlertEntity
import com.example.ubbbicicletas.data.local.GuardAlertStatus
import com.example.ubbbicicletas.data.local.IncidentEntity
import com.example.ubbbicicletas.data.local.ParkingRecordEntity
import com.example.ubbbicicletas.data.local.ParkingStatus
import com.example.ubbbicicletas.data.local.SessionPreferences
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.local.UserRole
import com.example.ubbbicicletas.data.local.VehicleEntity
import com.example.ubbbicicletas.data.local.VehicleType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.math.hypot
import kotlin.math.roundToInt

data class ParkingRecordDetail(
    val record: ParkingRecordEntity,
    val user: UserEntity?,
    val vehicle: VehicleEntity?,
    val rack: BikeRackEntity?
) {
    val durationMillis: Long
        get() {
            val end = record.checkOutMillis ?: System.currentTimeMillis()
            return (end - record.checkInMillis).coerceAtLeast(0L)
        }
}

data class RackAvailability(
    val rack: BikeRackEntity,
    val occupiedSpots: Map<Int, ParkingRecordDetail>
) {
    val occupiedCount: Int get() = occupiedSpots.size
    val availableCount: Int get() = (rack.capacidadTotal - occupiedCount).coerceAtLeast(0)
    val occupancyRatio: Float
        get() = if (rack.capacidadTotal == 0) 0f else (occupiedCount.toFloat() / rack.capacidadTotal).coerceIn(0f, 1f)
    val spotRange: IntRange
        get() = rack.spotStartNumber until (rack.spotStartNumber + rack.capacidadTotal)
}

data class StudentStats(
    val totalTrips: Int = 0,
    val totalDurationMinutes: Long = 0,
    val estimatedCo2SavedKg: Double = 0.0,
    val favoriteRackName: String = "Sin viajes aún"
)

data class IncidentDetail(
    val incident: IncidentEntity,
    val rack: BikeRackEntity?
)

data class GuardAlertDetail(
    val alert: GuardAlertEntity,
    val student: UserEntity?,
    val guard: UserEntity?,
    val rack: BikeRackEntity?
)

sealed class QrActionResult {
    data class ReadyToPark(val rack: BikeRackEntity, val spotNumber: Int, val qrCode: String) : QrActionResult()
    data class AlreadyParked(val activeRecord: ParkingRecordDetail, val scannedSpot: Int) : QrActionResult()
    data class SpotOccupiedByOther(val rack: BikeRackEntity, val spotNumber: Int, val occupiedSinceMillis: Long) : QrActionResult()
    data class InvalidQr(val rawContent: String, val reason: String) : QrActionResult()
    data class NoVehiclesRegistered(val rack: BikeRackEntity, val spotNumber: Int) : QrActionResult()
}

sealed class GuardVerifyResult {
    data class OccupiedSpot(val detail: ParkingRecordDetail) : GuardVerifyResult()
    data class EmptySpot(val rack: BikeRackEntity, val spotNumber: Int) : GuardVerifyResult()
    data class InvalidQr(val reason: String) : GuardVerifyResult()
}

@OptIn(ExperimentalCoroutinesApi::class)
class BikeUbbRepository(
    private val database: BikeUbbDatabase,
    private val sessionPreferences: SessionPreferences
) {
    private val dao: BikeUbbDao = database.dao()

    val currentUserId: StateFlow<Long?> = sessionPreferences.currentUserId

    suspend fun initialize() {
        BikeUbbDatabase.ensureSeeded(database)
    }

    val currentUser: Flow<UserEntity?> = sessionPreferences.currentUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observeUserById(id)
    }

    val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()

    val allRecordDetails: Flow<List<ParkingRecordDetail>> = combine(
        dao.observeAllRecords(),
        dao.observeAllUsers(),
        dao.observeAllVehicles(),
        dao.observeAllRacks()
    ) { records, users, vehicles, racks ->
        val userMap = users.associateBy { it.id }
        val vehicleMap = vehicles.associateBy { it.id }
        val rackMap = racks.associateBy { it.id }
        records.map { record ->
            ParkingRecordDetail(
                record = record,
                user = userMap[record.userId],
                vehicle = vehicleMap[record.vehicleId],
                rack = rackMap[record.rackId]
            )
        }
    }

    val activeRecordDetails: Flow<List<ParkingRecordDetail>> = combine(
        dao.observeActiveRecords(),
        dao.observeAllUsers(),
        dao.observeAllVehicles(),
        dao.observeAllRacks()
    ) { records, users, vehicles, racks ->
        val userMap = users.associateBy { it.id }
        val vehicleMap = vehicles.associateBy { it.id }
        val rackMap = racks.associateBy { it.id }
        records.map { record ->
            ParkingRecordDetail(
                record = record,
                user = userMap[record.userId],
                vehicle = vehicleMap[record.vehicleId],
                rack = rackMap[record.rackId]
            )
        }
    }

    val rackAvailabilities: Flow<List<RackAvailability>> = combine(
        dao.observeAllRacks(),
        activeRecordDetails
    ) { racks, activeDetails ->
        racks.map { rack ->
            val occupied = activeDetails
                .filter { it.record.rackId == rack.id }
                .associateBy { it.record.spotNumber }
            RackAvailability(rack = rack, occupiedSpots = occupied)
        }
    }

    val allIncidents: Flow<List<IncidentDetail>> = combine(
        dao.observeAllIncidents(),
        dao.observeAllRacks()
    ) { incidents, racks ->
        val rackMap = racks.associateBy { it.id }
        incidents.map { IncidentDetail(it, rackMap[it.rackId]) }
    }

    val allGuards: Flow<List<UserEntity>> = dao.observeAllUsers().map { users ->
        users.filter { it.userRole == UserRole.GUARD }
    }

    val allGuardAlerts: Flow<List<GuardAlertDetail>> = combine(
        dao.observeAllGuardAlerts(),
        dao.observeAllUsers(),
        dao.observeAllRacks()
    ) { alerts, users, racks ->
        val userMap = users.associateBy { it.id }
        val rackMap = racks.associateBy { it.id }
        alerts.map { alert ->
            GuardAlertDetail(
                alert = alert,
                student = userMap[alert.studentId],
                guard = userMap[alert.guardId],
                rack = rackMap[alert.rackId]
            )
        }
    }

    fun observeActiveAlertForCurrentStudent(): Flow<GuardAlertDetail?> =
        combine(sessionPreferences.currentUserId, allGuardAlerts) { userId, alerts ->
            if (userId == null) null else alerts.firstOrNull { it.alert.studentId == userId && it.alert.isActive }
        }

    fun observeActiveAlertsForCurrentGuard(): Flow<List<GuardAlertDetail>> =
        combine(sessionPreferences.currentUserId, allGuardAlerts) { guardId, alerts ->
            if (guardId == null) emptyList() else alerts.filter { it.alert.guardId == guardId && it.alert.isActive }
        }

    fun observeVehiclesForCurrentUser(): Flow<List<VehicleEntity>> =
        sessionPreferences.currentUserId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else dao.observeVehiclesForUser(id)
        }

    fun observeRecordsForCurrentUser(): Flow<List<ParkingRecordDetail>> =
        combine(sessionPreferences.currentUserId, allRecordDetails) { userId, all ->
            if (userId == null) emptyList() else all.filter { it.record.userId == userId }
        }

    fun observeActiveRecordForCurrentUser(): Flow<ParkingRecordDetail?> =
        combine(sessionPreferences.currentUserId, activeRecordDetails) { userId, active ->
            if (userId == null) null else active.firstOrNull { it.record.userId == userId }
        }

    fun observeStatsForCurrentUser(): Flow<StudentStats> =
        observeRecordsForCurrentUser().combine(flowOf(Unit)) { records, _ ->
            if (records.isEmpty()) {
                StudentStats()
            } else {
                val totalMinutes = records.sumOf { it.durationMillis / 60_000L }
                // Estimación conservadora: ~1.35 kg de CO2 ahorrados por viaje urbano ida/vuelta en bici o scooter
                val co2 = ((records.size * 1.35) * 10.0).roundToInt() / 10.0
                val favorite = records
                    .mapNotNull { it.rack?.nombre }
                    .groupingBy { it }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key ?: "Sin viajes aún"
                StudentStats(
                    totalTrips = records.size,
                    totalDurationMinutes = totalMinutes,
                    estimatedCo2SavedKg = co2,
                    favoriteRackName = favorite
                )
            }
        }

    // Auth & Session
    suspend fun loginAsDemoRole(role: UserRole): UserEntity? {
        initialize()
        val user = if (role == UserRole.GUARD) {
            // Si hay una alarma activa, iniciar sesión como el guardia más cercano asignado a esa alarma
            val activeAlert = dao.getActiveGuardAlerts().firstOrNull()
            if (activeAlert != null) {
                dao.getUserById(activeAlert.guardId) ?: dao.getFirstUserByRole(role.name)
            } else {
                dao.getFirstUserByRole(role.name)
            }
        } else {
            dao.getFirstUserByRole(role.name)
        } ?: return null
        sessionPreferences.setCurrentUserId(user.id)
        return user
    }

    suspend fun switchToGuardById(guardId: Long): UserEntity? {
        val guard = dao.getUserById(guardId) ?: return null
        if (guard.userRole != UserRole.GUARD) return null
        sessionPreferences.setCurrentUserId(guard.id)
        return guard
    }

    suspend fun loginByEmail(identifier: String): Result<UserEntity> {
        initialize()
        val clean = identifier.trim()
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Ingresa tu RUT o correo institucional."))
        val normalizedRut = clean.replace(".", "").replace("-", "").replace(" ", "").lowercase()
        val users = dao.getAllUsersOnce()
        val user = users.firstOrNull { u ->
            u.correoInstitucional.equals(clean, ignoreCase = true) ||
                u.correoPersonal.equals(clean, ignoreCase = true) ||
                u.rut.replace(".", "").replace("-", "").replace(" ", "").equals(normalizedRut, ignoreCase = true)
        } ?: return Result.failure(
            IllegalArgumentException("RUT o correo no registrado. Usa un acceso de prueba o crea tu cuenta.")
        )
        sessionPreferences.setCurrentUserId(user.id)
        return Result.success(user)
    }

    suspend fun registerStudent(
        nombre: String,
        rut: String,
        carrera: String,
        anioIngreso: String,
        telefono: String,
        correoInstitucional: String,
        correoPersonal: String,
        campus: String
    ): Result<UserEntity> {
        initialize()
        if (nombre.isBlank() || correoInstitucional.isBlank() || carrera.isBlank()) {
            return Result.failure(IllegalArgumentException("Completa nombre, carrera y correo institucional."))
        }
        val existing = dao.findUserByEmail(correoInstitucional.trim())
        if (existing != null) {
            return Result.failure(IllegalArgumentException("Ya existe una cuenta con ese correo institucional."))
        }
        val newUser = UserEntity(
            rut = rut.trim().ifBlank { "Sin RUT" },
            nombre = nombre.trim(),
            carrera = carrera.trim(),
            anioIngreso = anioIngreso.trim().ifBlank { "2026-1" },
            telefono = telefono.trim().ifBlank { "No registrado" },
            correoInstitucional = correoInstitucional.trim(),
            correoPersonal = correoPersonal.trim().ifBlank { correoInstitucional.trim() },
            role = UserRole.STUDENT.name,
            campus = campus.ifBlank { "Concepción" }
        )
        val id = dao.insertUser(newUser)
        val created = newUser.copy(id = id)
        sessionPreferences.setCurrentUserId(id)
        return Result.success(created)
    }

    suspend fun updateUserProfile(user: UserEntity) {
        dao.updateUser(user)
    }

    fun logout() {
        sessionPreferences.setCurrentUserId(null)
    }

    // Vehicles CRUD
    suspend fun saveVehicle(
        id: Long = 0,
        userId: Long,
        tipo: VehicleType,
        marca: String,
        modelo: String,
        color: String,
        numeroSerie: String,
        notas: String,
        esPrincipal: Boolean
    ): Result<Unit> {
        if (marca.isBlank() || modelo.isBlank() || color.isBlank()) {
            return Result.failure(IllegalArgumentException("Marca, modelo y color son obligatorios."))
        }
        val existing = dao.getVehiclesForUser(userId)
        val shouldBePrimary = esPrincipal || existing.isEmpty()
        if (shouldBePrimary) {
            dao.clearPrimaryVehicle(userId)
        }
        val entity = VehicleEntity(
            id = id,
            userId = userId,
            tipo = tipo.name,
            marca = marca.trim(),
            modelo = modelo.trim(),
            color = color.trim(),
            numeroSerie = numeroSerie.trim(),
            notas = notas.trim(),
            esPrincipal = shouldBePrimary
        )
        if (id == 0L) {
            dao.insertVehicle(entity)
        } else {
            dao.updateVehicle(entity)
        }
        return Result.success(Unit)
    }

    suspend fun setPrimaryVehicle(userId: Long, vehicleId: Long) {
        dao.clearPrimaryVehicle(userId)
        dao.setPrimaryVehicle(vehicleId)
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity): Result<Unit> {
        val active = dao.getActiveRecordForUser(vehicle.userId)
        if (active != null && active.vehicleId == vehicle.id) {
            return Result.failure(IllegalStateException("No puedes eliminar un vehículo que está estacionado actualmente."))
        }
        dao.deleteVehicle(vehicle)
        val remaining = dao.getVehiclesForUser(vehicle.userId)
        if (remaining.isNotEmpty() && remaining.none { it.esPrincipal }) {
            dao.setPrimaryVehicle(remaining.first().id)
        }
        return Result.success(Unit)
    }

    // QR Parsing & Parking Flows
    suspend fun resolveSpotFromQr(rawQr: String): Pair<BikeRackEntity, Int>? {
        val trimmed = rawQr.trim()
        val matchLegacy = LEGACY_QR_REGEX.matchEntire(trimmed)
        val spotNumber = if (matchLegacy != null) {
            matchLegacy.groupValues[1].toIntOrNull()
        } else {
            val matchCompact = COMPACT_QR_REGEX.matchEntire(trimmed)
            matchCompact?.groupValues?.get(1)?.toIntOrNull()
        } ?: return null

        val racks = dao.getAllRacks()
        val rack = racks.firstOrNull { r ->
            spotNumber >= r.spotStartNumber && spotNumber < r.spotStartNumber + r.capacidadTotal
        } ?: return null
        return rack to spotNumber
    }

    suspend fun evaluateStudentQrScan(userId: Long, rawQr: String): QrActionResult {
        val resolved = resolveSpotFromQr(rawQr)
            ?: return QrActionResult.InvalidQr(
                rawContent = rawQr,
                reason = "Formato esperado: UBB-BICI-Estacionamiento:<1..80>"
            )
        val (rack, spotNumber) = resolved

        val activeForUser = dao.getActiveRecordForUser(userId)
        if (activeForUser != null) {
            val detail = ParkingRecordDetail(
                record = activeForUser,
                user = dao.getUserById(activeForUser.userId),
                vehicle = dao.getVehicleById(activeForUser.vehicleId),
                rack = dao.getRackById(activeForUser.rackId)
            )
            return QrActionResult.AlreadyParked(detail, spotNumber)
        }

        val activeAtSpot = dao.getActiveRecordAtSpot(rack.id, spotNumber)
        if (activeAtSpot != null) {
            return QrActionResult.SpotOccupiedByOther(
                rack = rack,
                spotNumber = spotNumber,
                occupiedSinceMillis = activeAtSpot.checkInMillis
            )
        }

        val vehicles = dao.getVehiclesForUser(userId)
        if (vehicles.isEmpty()) {
            return QrActionResult.NoVehiclesRegistered(rack, spotNumber)
        }

        val normalizedQr = "UBB-BICI-Estacionamiento:$spotNumber"
        return QrActionResult.ReadyToPark(rack, spotNumber, normalizedQr)
    }

    suspend fun confirmCheckIn(
        userId: Long,
        vehicleId: Long,
        rackId: Long,
        spotNumber: Int,
        qrCode: String
    ): Result<ParkingRecordEntity> {
        if (dao.getActiveRecordForUser(userId) != null) {
            return Result.failure(IllegalStateException("Ya tienes un estacionamiento activo."))
        }
        if (dao.getActiveRecordAtSpot(rackId, spotNumber) != null) {
            return Result.failure(IllegalStateException("El puesto #$spotNumber acaba de ser ocupado."))
        }
        val record = ParkingRecordEntity(
            userId = userId,
            vehicleId = vehicleId,
            rackId = rackId,
            spotNumber = spotNumber,
            qrCode = qrCode,
            checkInMillis = System.currentTimeMillis(),
            checkOutMillis = null,
            status = ParkingStatus.ACTIVE.name
        )
        val id = dao.insertRecord(record)
        return Result.success(record.copy(id = id))
    }

    suspend fun checkOutRecord(recordId: Long, byGuard: Boolean = false, guardNote: String = ""): Result<Unit> {
        val record = dao.getRecordById(recordId)
            ?: return Result.failure(IllegalArgumentException("Registro no encontrado."))
        if (!record.isActive) {
            return Result.failure(IllegalStateException("Este registro ya fue finalizado."))
        }
        val updated = record.copy(
            checkOutMillis = System.currentTimeMillis(),
            status = if (byGuard) ParkingStatus.GUARD_RELEASED.name else ParkingStatus.COMPLETED.name,
            guardNote = guardNote.ifBlank { record.guardNote }
        )
        dao.updateRecord(updated)
        return Result.success(Unit)
    }

    // Guard Operations
    suspend fun verifyQrAsGuard(rawQr: String): GuardVerifyResult {
        val resolved = resolveSpotFromQr(rawQr)
            ?: return GuardVerifyResult.InvalidQr("Código QR no reconocido. Usa UBB-BICI-Estacionamiento:<1..80>.")
        val (rack, spotNumber) = resolved
        val active = dao.getActiveRecordAtSpot(rack.id, spotNumber)
            ?: return GuardVerifyResult.EmptySpot(rack, spotNumber)

        val detail = ParkingRecordDetail(
            record = active,
            user = dao.getUserById(active.userId),
            vehicle = dao.getVehicleById(active.vehicleId),
            rack = rack
        )
        return GuardVerifyResult.OccupiedSpot(detail)
    }

    suspend fun createIncident(
        rackId: Long,
        spotNumber: Int?,
        recordId: Long?,
        reporterName: String,
        tipo: String,
        descripcion: String,
        severity: String
    ): Result<Unit> {
        if (tipo.isBlank() || descripcion.isBlank()) {
            return Result.failure(IllegalArgumentException("Completa el tipo y descripción de la incidencia."))
        }
        dao.insertIncident(
            IncidentEntity(
                rackId = rackId,
                spotNumber = spotNumber,
                recordId = recordId,
                reporterName = reporterName,
                tipo = tipo.trim(),
                descripcion = descripcion.trim(),
                severity = severity,
                createdAtMillis = System.currentTimeMillis(),
                resolved = false
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleIncidentResolved(incident: IncidentEntity) {
        val nowResolved = !incident.resolved
        dao.updateIncident(
            incident.copy(
                resolved = nowResolved,
                resolvedAtMillis = if (nowResolved) System.currentTimeMillis() else null
            )
        )
    }

    // Guard Proximity Dispatch & Alerts
    suspend fun callNearestGuard(
        studentId: Long,
        rackId: Long,
        spotNumber: Int?,
        reason: String,
        note: String
    ): Result<GuardAlertDetail> {
        val existing = dao.getActiveAlertForStudent(studentId)
        if (existing != null) {
            return Result.failure(IllegalStateException("Ya tienes un llamado activo a un guardia."))
        }
        val rack = dao.getRackById(rackId)
            ?: return Result.failure(IllegalArgumentException("Bicicletero no encontrado."))
        val guards = dao.getUsersByRole(UserRole.GUARD.name)
        if (guards.isEmpty()) {
            return Result.failure(IllegalStateException("No hay guardias disponibles en turno."))
        }

        val nearest = findNearestGuard(guards, rack)
            ?: return Result.failure(IllegalStateException("No se pudo ubicar un guardia cercano."))
        val (nearestGuard, distanceMeters) = nearest

        val entity = GuardAlertEntity(
            studentId = studentId,
            guardId = nearestGuard.id,
            rackId = rack.id,
            spotNumber = spotNumber,
            reason = reason.trim().ifBlank { "Asistencia en bicicletero" },
            note = note.trim(),
            distanceMeters = distanceMeters,
            status = GuardAlertStatus.PENDING.name,
            createdAtMillis = System.currentTimeMillis()
        )
        val id = dao.insertGuardAlert(entity)
        val student = dao.getUserById(studentId)
        return Result.success(
            GuardAlertDetail(
                alert = entity.copy(id = id),
                student = student,
                guard = nearestGuard,
                rack = rack
            )
        )
    }

    suspend fun acknowledgeGuardAlert(alertId: Long): Result<Unit> {
        val alert = dao.getGuardAlertById(alertId)
            ?: return Result.failure(IllegalArgumentException("Alerta no encontrada."))
        dao.updateGuardAlert(
            alert.copy(
                status = GuardAlertStatus.EN_ROUTE.name,
                acknowledgedAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun resolveGuardAlert(alertId: Long): Result<Unit> {
        val alert = dao.getGuardAlertById(alertId)
            ?: return Result.failure(IllegalArgumentException("Alerta no encontrada."))
        dao.updateGuardAlert(
            alert.copy(
                status = GuardAlertStatus.RESOLVED.name,
                resolvedAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun cancelGuardAlert(alertId: Long): Result<Unit> {
        val alert = dao.getGuardAlertById(alertId)
            ?: return Result.failure(IllegalArgumentException("Alerta no encontrada."))
        dao.updateGuardAlert(
            alert.copy(
                status = GuardAlertStatus.CANCELLED.name,
                resolvedAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    companion object {
        private val LEGACY_QR_REGEX = Regex("^UBB-BICI-Estacionamiento:(\\d+)$", RegexOption.IGNORE_CASE)
        private val COMPACT_QR_REGEX = Regex("^#?(\\d+)$")

        fun calculateCampusDistanceMeters(x1: Float, y1: Float, x2: Float, y2: Float): Int {
            val dx = (x2 - x1) * 420f
            val dy = (y2 - y1) * 300f
            return hypot(dx, dy).roundToInt().coerceAtLeast(15)
        }

        fun findNearestGuard(guards: List<UserEntity>, rack: BikeRackEntity): Pair<UserEntity, Int>? {
            return guards
                .map { guard -> guard to calculateCampusDistanceMeters(guard.posX, guard.posY, rack.posX, rack.posY) }
                .minByOrNull { it.second }
        }
    }
}
