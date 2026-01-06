package com.example.googlehealthconnectcustomapplication

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home: BottomNavItem("home", "Home", Icons.Filled.Home)
    data object Read: BottomNavItem("read", "Read", Icons.Filled.Menu)
}
