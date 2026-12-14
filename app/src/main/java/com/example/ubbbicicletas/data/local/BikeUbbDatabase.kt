package com.example.ubbbicicletas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        UserEntity::class,
        VehicleEntity::class,
        BikeRackEntity::class,
        ParkingRecordEntity::class,
        IncidentEntity::class,
        GuardAlertEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BikeUbbDatabase : RoomDatabase() {
    abstract fun dao(): BikeUbbDao

    companion object {
        @Volatile
        private var INSTANCE: BikeUbbDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): BikeUbbDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BikeUbbDatabase::class.java,
                    "bike_ubb_v2.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(db: BikeUbbDatabase) {
            seedMutex.withLock {
                val dao = db.dao()
                if (dao.countUsers() == 0) {
                    dao.insertUsers(SeedData.users())
                    dao.insertVehicles(SeedData.vehicles())
                    dao.insertRacks(SeedData.bikeRacks())
                    dao.insertRecords(SeedData.parkingRecords())
                    dao.insertIncidents(SeedData.incidents())
                }
            }
        }
    }
}
