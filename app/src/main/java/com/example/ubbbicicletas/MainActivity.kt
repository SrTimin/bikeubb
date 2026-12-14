package com.example.ubbbicicletas

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ubbbicicletas.ui.BikeUbbApp
import com.example.ubbbicicletas.ui.viewmodel.BikeUbbViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val app = application as BikeUbbApplication
        val factory = BikeUbbViewModel.factory(app.repository)

        setContent {
            val viewModel: BikeUbbViewModel = viewModel(factory = factory)
            BikeUbbApp(viewModel = viewModel)
        }
    }
}
