package com.example.tripnotes.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.ui.screens.profilesettings.ProfileViewModel
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.widgets.HeaderPlain
import com.example.tripnotes.ui.widgets.HeaderWithBack
import com.example.tripnotes.util.AppLinks
import com.example.tripnotes.util.formatIsoDate
import com.example.tripnotes.util.isoDateToUtcMillis
import com.example.tripnotes.util.utcMillisToIsoDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBackClick: () -> Unit = {},
    onAccountDeleted: () -> Unit = {},
    onSignedOut: () -> Unit = {},
    viewModel: ProfileViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadProfile() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val uriHandler = LocalUriHandler.current

    if (state.isLoading) {
        Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        return
    }

    val profile = state.profile
    if (profile == null) {
        Box(Modifier.fillMaxSize()) {
            Text(state.error ?: "Профиль не найден", Modifier.align(Alignment.Center))
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        HeaderWithBack (title = "Профиль", onBackClick=onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

                // Аватар-заглушка (avatar_url пока не поддерживаем загрузкой)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(96.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Email (read-only)
                SettingsRow(
                    label = "Email",
                    value = profile.email ?: "—"
                )

                // Имя (редактируемое)
                OutlinedTextField(
                    value = state.effectiveName,
                    onValueChange = viewModel::setName,
                    label = { Text("Имя") },
                    placeholder = { Text("Не указано") },
                    singleLine = true,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                // Дата рождения (редактируемая, опциональная)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Дата рождения", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                state.effectiveDateOfBirth
                                    ?.let { formatIsoDate(it) }
                                    ?: "Не указана",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.save { onBackClick() } },
                    enabled = state.hasChanges && !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Сохранить")
                    }
                }

                TextButton(onClick = { uriHandler.openUri(AppLinks.PRIVACY_POLICY_URL) }) {
                    Text("Политика конфиденциальности")
                }

                OutlinedButton(
                    onClick = { showSignOutDialog = true },
                    enabled = !state.isSaving && !state.isDeleting && !state.isSigningOut,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isSigningOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text("Выйти из аккаунта")
                    }
                }

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !state.isSaving && !state.isDeleting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("Удалить аккаунт")
                    }
                }
            }
        }

        if (showDatePicker) {
            val current = state.effectiveDateOfBirth
            val pickerState = rememberDatePickerState(
                initialSelectedDateMillis = current?.let { isoDateToUtcMillis(it) }
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let {
                            viewModel.setDateOfBirth(utcMillisToIsoDate(it))
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Удалить аккаунт?") },
                text = {
                    Text(
                        "Аккаунт и все ваши поездки будут удалены безвозвратно. " +
                                "Действие нельзя отменить."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.deleteAccount { onAccountDeleted() }
                    }) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") }
                }
            )
        }

        if (showSignOutDialog) {
            AlertDialog(
                onDismissRequest = { showSignOutDialog = false },
                title = { Text("Выйти из аккаунта?") },
                text = { Text("Ваши поездки сохранятся. Для продолжения нужно будет войти снова.") },
                confirmButton = {
                    TextButton(onClick = {
                        showSignOutDialog = false
                        viewModel.signOut { onSignedOut() }
                    }) { Text("Выйти") }
                },
                dismissButton = {
                    TextButton(onClick = { showSignOutDialog = false }) { Text("Отмена") }
                }
            )
        }


        state.error?.let { msg ->
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Ошибка") },
                text = { Text(msg) },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearError() }) { Text("ОК") }
                }
            )
        }
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = OnBackground.copy(alpha = 0.6f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = OnBackground
        )
    }
}