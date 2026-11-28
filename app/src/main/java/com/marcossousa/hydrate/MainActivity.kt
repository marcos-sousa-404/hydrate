package com.marcossousa.hydrate

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marcossousa.hydrate.data.AppDatabase
import com.marcossousa.hydrate.data.WaterRepository
import com.marcossousa.hydrate.ui.HydrateApp
import com.marcossousa.hydrate.ui.theme.HydrateTheme
import com.marcossousa.hydrate.viewmodel.WaterViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
            )
        )
        val repository = WaterRepository(
            AppDatabase.getInstance(applicationContext).waterIntakeDao(),
            getSharedPreferences("water_tracker_preferences", Context.MODE_PRIVATE)
        )
        setContent {
            val waterViewModel: WaterViewModel = viewModel { WaterViewModel(repository) }
            HydrateTheme {
                HydrateApp(waterViewModel)
            }
        }
    }
}

