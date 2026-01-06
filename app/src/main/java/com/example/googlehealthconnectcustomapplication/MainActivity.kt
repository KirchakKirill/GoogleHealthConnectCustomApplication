package com.example.googlehealthconnectcustomapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.googlehealthconnectcustomapplication.DataScreen.HealthDataViewModel
import com.example.googlehealthconnectcustomapplication.navigation.NavigationConfiguration
import com.example.googlehealthconnectcustomapplication.ui.theme.GoogleHealthConnectCustomApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val healthDataViewModel: HealthDataViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoogleHealthConnectCustomApplicationTheme {
                NavigationConfiguration(healthDataViewModel)
            }
        }
    }
}

