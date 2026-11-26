package com.example.tripnotes.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.ui.widgets.FooterWithPrimaryButton
import com.example.tripnotes.ui.widgets.HeaderWithProfile

@Composable
fun ColumnScope.ContentFiller(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun CommonLayout(
    onProfileClick: () -> Unit = {},
    onButtonClick: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        HeaderWithProfile (
            title = "Заголовок",
            onProfileClick = onProfileClick
        )

        ContentFiller(content)

        FooterWithPrimaryButton(
            buttonText = "Кнопка",
            onButtonClick = onButtonClick
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CommonLayoutPreview() {
    TripNotesTheme {
        CommonLayout() {
            Text("Здесь будет контент экрана")
        }
    }
}