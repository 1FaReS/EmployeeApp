package com.company.directory.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

data class ThemeController(
    val isDarkTheme: Boolean,
    val onDarkThemeChange: (Boolean) -> Unit
)

val LocalThemeController = staticCompositionLocalOf {
    ThemeController(
        isDarkTheme = false,
        onDarkThemeChange = {}
    )
}

@Composable
fun ProvideThemeController(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalThemeController provides ThemeController(
            isDarkTheme = isDarkTheme,
            onDarkThemeChange = onDarkThemeChange
        ),
        content = content
    )
}
