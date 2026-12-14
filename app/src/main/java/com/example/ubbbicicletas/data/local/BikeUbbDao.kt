package com.example.ubbbicicletas.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BikeUbbDao {

    // Users
    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT * FROM users ORDER BY role ASC, nombre ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersOnce(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(correoInstitucional) = LOWER(:email) OR LOWER(correoPersonal) = LOWER(:email) LIMIT 1")
    suspend fun findUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY id ASC LIMIT 1")
    suspend fun getFirstUserByRole(role: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY id ASC")
    suspend fun getUsersByRole(role: String): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Vehicles
    @Query("SELECT * FROM vehicles WHERE userId = :userId ORDER BY esPrincipal DESC, id DESC")
    fun observeVehiclesForUser(userId: Long): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles")
    fun observeAllVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE userId = :userId ORDER BY esPrincipal DESC, id DESC")
    suspend fun getVehiclesForUser(userId: Long): List<VehicleEntity>

    @Query("SELECT * FROM vehicles WHERE id = :vehicleId")
    suspend fun getVehicleById(vehicleId: Long): VehicleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicles(vehicles: List<VehicleEntity>)

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    @Query("UPDATE vehicles SET esPrincipal = 0 WHERE userId = :userId")
    suspend fun clearPrimaryVehicle(userId: Long)

    @Query("UPDATE vehicles SET esPrincipal = 1 WHERE id = :vehicleId")
    suspend fun setPrimaryVehicle(vehicleId: Long)

    // Bike Racks
    @Query("SELECT * FROM bike_racks ORDER BY id ASC")
    fun observeAllRacks(): Flow<List<BikeRackEntity>>

    @Query("SELECT * FROM bike_racks ORDER BY id ASC")
    suspend fun getAllRacks(): List<BikeRackEntity>

    @Query("SELECT * FROM bike_racks WHERE id = :rackId")
    suspend fun getRackById(rackId: Long): BikeRackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRacks(racks: List<BikeRackEntity>)

    // Parking Records
    @Query("SELECT * FROM parking_records ORDER BY checkInMillis DESC")
    fun observeAllRecords(): Flow<List<ParkingRecordEntity>>

    @Query("SELECT * FROM parking_records WHERE userId = :userId ORDER BY checkInMillis DESC")
    fun observeRecordsForUser(userId: Long): Flow<List<ParkingRecordEntity>>

    @Query("SELECT * FROM parking_records WHERE status = 'ACTIVE' ORDER BY checkInMillis DESC")
    fun observeActiveRecords(): Flow<List<ParkingRecordEntity>>

    @Query("SELECT * FROM parking_records WHERE userId = :userId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveRecordForUser(userId: Long): ParkingRecordEntity?

    @Query("SELECT * FROM parking_records WHERE rackId = :rackId AND spotNumber = :spotNumber AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveRecordAtSpot(rackId: Long, spotNumber: Int): ParkingRecordEntity?

    @Query("SELECT * FROM parking_records WHERE spotNumber = :globalSpot AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveRecordByGlobalSpot(globalSpot: Int): ParkingRecordEntity?

    @Query("SELECT * FROM parking_records WHERE id = :recordId")
    suspend fun getRecordById(recordId: Long): ParkingRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ParkingRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<ParkingRecordEntity>)

    @Update
    suspend fun updateRecord(record: ParkingRecordEntity)

    // Incidents
    @Query("SELECT * FROM incidents ORDER BY resolved ASC, createdAtMillis DESC")
    fun observeAllIncidents(): Flow<List<IncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: IncidentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncidents(incidents: List<IncidentEntity>)

    @Update
    suspend fun updateIncident(incident: IncidentEntity)

    // Guard Alerts
    @Query("SELECT * FROM guard_alerts ORDER BY createdAtMillis DESC")
    fun observeAllGuardAlerts(): Flow<List<GuardAlertEntity>>

    @Query("SELECT * FROM guard_alerts WHERE status IN ('PENDING', 'EN_ROUTE') ORDER BY createdAtMillis DESC")
    suspend fun getActiveGuardAlerts(): List<GuardAlertEntity>

    @Query("SELECT * FROM guard_alerts WHERE studentId = :studentId AND status IN ('PENDING', 'EN_ROUTE') LIMIT 1")
    suspend fun getActiveAlertForStudent(studentId: Long): GuardAlertEntity?

    @Query("SELECT * FROM guard_alerts WHERE id = :alertId")
    suspend fun getGuardAlertById(alertId: Long): GuardAlertEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardAlert(alert: GuardAlertEntity): Long

    @Update
    suspend fun updateGuardAlert(alert: GuardAlertEntity)
}
