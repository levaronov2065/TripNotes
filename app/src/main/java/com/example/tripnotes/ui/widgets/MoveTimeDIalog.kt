package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MoveTimeDialog(
    message: String,
    startTime: String,
    endTime: String,
    onStartTimeChanged: (String) -> Unit,
    onEndTimeChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Конфликт времени")
        },
        text = {
            Column {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                TimeRow(
                    label = "Начало",
                    time = startTime,
                    onClick = {
                        showTimePicker(
                            context = context,
                            initialTime = startTime,
                            onTimeSelected = onStartTimeChanged
                        )
                    }
                )

                TimeRow(
                    label = "Окончание",
                    time = endTime,
                    onClick = {
                        showTimePicker(
                            context = context,
                            initialTime = endTime,
                            onTimeSelected = onEndTimeChanged
                        )
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Перенести")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена")
            }
        }
    )
}