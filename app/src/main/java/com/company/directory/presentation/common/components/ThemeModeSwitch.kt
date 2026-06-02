package com.company.directory.presentation.common.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.company.directory.presentation.common.theme.LocalThemeController

@Composable
fun ThemeModeSwitch(modifier: Modifier = Modifier) {
    val themeController = LocalThemeController.current

    Switch(
        checked = themeController.isDarkTheme,
        onCheckedChange = themeController.onDarkThemeChange,
        modifier = modifier
            .padding(horizontal = 2.dp)
            .scale(0.82f)
            .semantics {
                contentDescription = if (themeController.isDarkTheme) {
                    "Switch to light mode"
                } else {
                    "Switch to dark mode"
                }
            },
        thumbContent = {
            Icon(
                imageVector = if (themeController.isDarkTheme) {
                    Icons.Outlined.DarkMode
                } else {
                    Icons.Outlined.LightMode
                },
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        }
    )
}
