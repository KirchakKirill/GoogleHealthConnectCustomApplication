package com.example.googlehealthconnectcustomapplication.navigation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.PermissionController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.googlehealthconnectcustomapplication.BottomNavItem
import com.example.googlehealthconnectcustomapplication.DataScreen.HealthDataViewModel
import com.example.googlehealthconnectcustomapplication.DataScreen.HealthPermissionsGrantedStatus
import com.example.googlehealthconnectcustomapplication.DataScreen.HomeScreen
import com.example.googlehealthconnectcustomapplication.DataScreen.ReadDataHealthScreen

@Composable
fun NavigationConfiguration(healthDataViewModel: HealthDataViewModel) {

    val navController = rememberNavController()
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Read
    )

    val healthStatus by healthDataViewModel.statusGoogleHealthConnect.collectAsState()
    val providerPackageName = "com.google.android.apps.healthdata"
    val permissions = healthDataViewModel.PERMISSIONS
    val contract = PermissionController.createRequestPermissionResultContract(providerPackageName)
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(contract) { granted ->
        if (granted.containsAll(permissions)) {
            healthDataViewModel.updateStatus(HealthPermissionsGrantedStatus.Granted)
            Toast.makeText(context, "All permissions granted", Toast.LENGTH_LONG).show()
        }
    }
    var errorMsg: String? = null
    var showDialog by remember { mutableStateOf(false) }
    var grantedFlag by remember { mutableStateOf(false) }

    LaunchedEffect(healthStatus) {
        when (healthStatus) {

            is HealthPermissionsGrantedStatus.NotGranted -> {
                grantedFlag = false
                showDialog = true
            }

            is HealthPermissionsGrantedStatus.Granted -> {
                grantedFlag = true
            }

            is HealthPermissionsGrantedStatus.UnavailableHealthConnect -> {
                grantedFlag = false
                navController.navigate("error")
            }

            is HealthPermissionsGrantedStatus.Error -> {
                grantedFlag = false
                errorMsg = (healthStatus as HealthPermissionsGrantedStatus.Error).message
                navController.navigate("error")
            }

            else -> Unit
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStateEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStateEntry?.destination?.route

                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                healthDataViewModel.checkPermissionAndRun(
                                    context,
                                    providerPackageName
                                )

                                if (grantedFlag) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }

                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }

                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {

            composable(BottomNavItem.Home.route) {
                HomeScreen(showDialog, { showDialog = false }) {
                    launcher.launch(permissions)
                    showDialog = false
                }
            }
            composable(BottomNavItem.Read.route) {
                ReadDataHealthScreen(healthDataViewModel)
            }
            composable("error") {
                ErrorScreen(
                    onPrimaryClick = { navController.popBackStack() },
                    primaryButtonText = "Назад",
                    message = errorMsg ?: "Google health connect не доступен на этом устройстве."
                )
            }
        }
    }
}