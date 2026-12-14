package com.example.ubbbicicletas

import android.app.Application
import com.example.ubbbicicletas.data.local.BikeUbbDatabase
import com.example.ubbbicicletas.data.local.SessionPreferences
import com.example.ubbbicicletas.data.repository.BikeUbbRepository

class BikeUbbApplication : Application() {
    val database: BikeUbbDatabase by lazy { BikeUbbDatabase.getInstance(this) }
    val sessionPreferences: SessionPreferences by lazy { SessionPreferences(this) }
    val repository: BikeUbbRepository by lazy { BikeUbbRepository(database, sessionPreferences) }
}
