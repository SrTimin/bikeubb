package com.example.ubbbicicletas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    STUDENT,
    GUARD
}

enum class VehicleType(val label: String) {
    BICICLETA("Bicicleta"),
    SCOOTER("Scooter eléctrico")
}

enum class ParkingStatus {
    ACTIVE,
    COMPLETED,
    GUARD_RELEASED
}

enum class GuardAlertStatus(val label: String) {
    PENDING("Alarma activa"),
    EN_ROUTE("Guardia en camino"),
    RESOLVED("Atendida"),
    CANCELLED("Cancelada")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rut: String,
    val nombre: String,
    val carrera: String,
    val anioIngreso: String,
    val telefono: String,
    val correoInstitucional: String,
    val correoPersonal: String,
    val role: String = UserRole.STUDENT.name,
    val campus: String = "Concepción",
    val guardZone: String = "",
    val posX: Float = 0.5f,
    val posY: Float = 0.5f
) {
    val userRole: UserRole
        get() = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.STUDENT)
}

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val tipo: String = VehicleType.BICICLETA.name,
    val marca: String,
    val modelo: String,
    val color: String,
    val numeroSerie: String = "",
    val notas: String = "",
    val esPrincipal: Boolean = false
) {
    val vehicleType: VehicleType
        get() = runCatching { VehicleType.valueOf(tipo) }.getOrDefault(VehicleType.BICICLETA)

    val displayName: String
        get() = "$marca $modelo"
}

@Entity(tableName = "bike_racks")
data class BikeRackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigo: String,
    val nombre: String,
    val campus: String,
    val zona: String,
    val capacidadTotal: Int,
    val tieneTecho: Boolean,
    val tieneCamaras: Boolean,
    val tieneGuardia: Boolean,
    val horario: String,
    val posX: Float,
    val posY: Float,
    val spotStartNumber: Int
)

@Entity(tableName = "parking_records")
data class ParkingRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val vehicleId: Long,
    val rackId: Long,
    val spotNumber: Int,
    val qrCode: String,
    val checkInMillis: Long,
    val checkOutMillis: Long? = null,
    val status: String = ParkingStatus.ACTIVE.name,
    val guardNote: String = ""
) {
    val parkingStatus: ParkingStatus
        get() = runCatching { ParkingStatus.valueOf(status) }.getOrDefault(ParkingStatus.ACTIVE)

    val isActive: Boolean
        get() = parkingStatus == ParkingStatus.ACTIVE
}

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rackId: Long,
    val spotNumber: Int?,
    val recordId: Long?,
    val reporterName: String,
    val tipo: String,
    val descripcion: String,
    val severity: String = "MEDIA", // BAJA, MEDIA, ALTA
    val createdAtMillis: Long,
    val resolved: Boolean = false,
    val resolvedAtMillis: Long? = null
)

@Entity(tableName = "guard_alerts")
data class GuardAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val guardId: Long,
    val rackId: Long,
    val spotNumber: Int? = null,
    val reason: String,
    val note: String = "",
    val distanceMeters: Int,
    val status: String = GuardAlertStatus.PENDING.name,
    val createdAtMillis: Long,
    val acknowledgedAtMillis: Long? = null,
    val resolvedAtMillis: Long? = null
) {
    val alertStatus: GuardAlertStatus
        get() = runCatching { GuardAlertStatus.valueOf(status) }.getOrDefault(GuardAlertStatus.PENDING)

    val isActive: Boolean
        get() = alertStatus == GuardAlertStatus.PENDING || alertStatus == GuardAlertStatus.EN_ROUTE
}
