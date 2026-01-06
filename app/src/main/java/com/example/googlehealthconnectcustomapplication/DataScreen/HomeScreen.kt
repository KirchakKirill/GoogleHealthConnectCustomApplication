package com.example.googlehealthconnectcustomapplication.DataScreen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.googlehealthconnectcustomapplication.navigation.PermissionsRequiredDialog

@Composable
fun HomeScreen(showDialog: Boolean,  onDismiss: () -> Unit, onOpen: () -> Unit) {

    if (showDialog) {
        PermissionsRequiredDialog( onOpen, onDismiss)
    }
    WelcomePart()
}

@Composable
fun WelcomePart() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Приветствуем!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Добро пожаловать в приложение\nGoogle Health Connect Custom Application",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Чтобы иметь доступ к функционалу приложения, " +
                    "нужно дать соответствующие разрешения.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}
