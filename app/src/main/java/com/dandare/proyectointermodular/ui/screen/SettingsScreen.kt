package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dandare.proyectointermodular.ui.components.common.VaultNavigationBar
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.navigation.Screen
import com.dandare.proyectointermodular.ui.theme.LocalThemeModeState
import com.dandare.proyectointermodular.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val themeModeState = LocalThemeModeState.current
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = "SETTINGS",
                showBackButton = true,
                onBackClick = onNavigateBack,
                showProfile = false
            )
        },
        bottomBar = {
            VaultNavigationBar(
                currentRoute = "settings",
                onNavigate = onNavigate
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Account Section
            SettingsSectionHeader("Account")
            SettingsItem(
                icon = Icons.Default.AccountCircle,
                title = "Account Settings",
                subtitle = "Profile picture, name, and password",
                onClick = { onNavigate(Screen.AccountSettings.route) }
            )

            // Appearance Section
            SettingsSectionHeader("Appearance")
            
            SettingsItem(
                icon = Icons.Default.Palette,
                title = "App Theme",
                subtitle = when (themeModeState.value) {
                    ThemeMode.LIGHT -> "Light"
                    ThemeMode.DARK -> "Dark"
                    ThemeMode.SYSTEM -> "System Default"
                }
            ) { showThemeDialog = true }

            // Notifications Section (Placeholder)
            SettingsSectionHeader("Notifications")
            
            SettingsToggleItem(
                icon = Icons.Default.Notifications,
                title = "Push Notifications",
                subtitle = "Receive alerts for meetings and new games",
                checked = true,
                onCheckedChange = {}
            )

            // Privacy Section (Placeholder)
            SettingsSectionHeader("Privacy")
            
            SettingsItem(
                icon = Icons.Default.Lock,
                title = "Profile Visibility",
                subtitle = "Public",
                onClick = {}
            )
            
            SettingsItem(
                icon = Icons.Default.DataUsage,
                title = "Data Usage",
                subtitle = "Manage your cached data",
                onClick = {}
            )

            // About Section
            SettingsSectionHeader("About")
            
            SettingsItem(
                icon = Icons.Default.Info,
                title = "App Version",
                subtitle = "1.0.0-alpha",
                onClick = {}
            )
            
            SettingsItem(
                icon = Icons.Default.Description,
                title = "Terms of Service",
                onClick = {}
            )
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Select Theme") },
            text = {
                Column {
                    ThemeOption("Light", themeModeState.value == ThemeMode.LIGHT) {
                        themeModeState.value = ThemeMode.LIGHT
                        showThemeDialog = false
                    }
                    ThemeOption("Dark", themeModeState.value == ThemeMode.DARK) {
                        themeModeState.value = ThemeMode.DARK
                        showThemeDialog = false
                    }
                    ThemeOption("System Default", themeModeState.value == ThemeMode.SYSTEM) {
                        themeModeState.value = ThemeMode.SYSTEM
                        showThemeDialog = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun ThemeOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
