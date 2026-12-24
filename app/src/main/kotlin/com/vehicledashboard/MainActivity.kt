package com.vehicledashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vehicledashboard.core.designsystem.theme.VehicleDashboardTheme
import com.vehicledashboard.ui.VehicleDashboardApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VehicleDashboardTheme {
                VehicleDashboardApp()
            }
        }
    }
}
