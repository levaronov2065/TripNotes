package com.example.tripnotes.ui.widgets

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.ui.unit.dp

@Composable
private fun Header(
    title: String,
    onIconClick: () -> Unit = {},
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.secondary)
            .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )

        if (icon != null) {
            IconButton(onClick = onIconClick) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun HeaderPlain(
    title: String,
) {
    Header(
        title = title,
        onIconClick = {},
        icon = null
    )
}

@Composable
fun HeaderWithProfile(
    title: String,
    onProfileClick: () -> Unit
) {
    Header(
        title = title,
        onIconClick = onProfileClick,
        icon = Icons.Default.AccountCircle,
        iconContentDescription = "Профиль"
    )
}

@Composable
fun HeaderWithSettings(
    title: String,
    onSettingsClick: () -> Unit
) {
    Header(
        title = title,
        onIconClick = onSettingsClick,
        icon = Icons.Default.Settings,
        iconContentDescription = "Настройки"
    )
}