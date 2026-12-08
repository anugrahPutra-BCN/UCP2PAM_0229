package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF2E7D32)

private val colors = lightColorScheme(
    primary = Green,
    secondary = Color(0xFF8D6E63),
    tertiary = Color(0xFFF9A825)
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
