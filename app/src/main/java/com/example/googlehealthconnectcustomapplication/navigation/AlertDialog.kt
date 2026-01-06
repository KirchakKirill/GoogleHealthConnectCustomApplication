package com.example.googlehealthconnectcustomapplication.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun PermissionsRequiredDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Требуются разрешения")
        },
        text = {
            Text(
                "Для корректной работы приложения необходимо предоставить доступ. " +
                        "Пожалуйста, включите разрешения в настройках."
            )
        },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text("Предоставить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Назад")
            }
        }
    )
}
