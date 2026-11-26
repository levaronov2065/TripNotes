package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.ui.theme.TripNotesTheme

@Composable
fun FooterWithPrimaryButton(
    buttonText: String,
    onButtonClick: () -> Unit = {}
) {
    PrimaryButton(
        text = buttonText,
        onClick = onButtonClick,
    )
}

@Preview(showBackground = true)
@Composable
fun FooterWithPrimaryButtonPreview() {
    TripNotesTheme {
        FooterWithPrimaryButton(buttonText = "КНОПКА")
    }
}

@Composable
fun CreateTripFooter(
    onBackClick: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SquareIconButton(
            icon = Icons.Default.ArrowBackIosNew,
            contentDescription = "Назад",
            onClick = onBackClick
        )
        SquareIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Подтвердить",
            onClick = onConfirmClick
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CreateTripFooterPreview() {
    TripNotesTheme {
        CreateTripFooter(onBackClick = {}, onConfirmClick = {})
    }
}