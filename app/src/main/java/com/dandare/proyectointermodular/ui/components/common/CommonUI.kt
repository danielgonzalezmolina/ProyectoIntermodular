package com.dandare.proyectointermodular.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * Barra superior de la aplicación GameVault.
 *
 * Muestra el título de la pantalla en el color primario del tema. Opcionalmente
 * muestra un botón de retroceso a la izquierda y/o el avatar del usuario a la derecha.
 *
 * @param title Texto del título mostrado en la barra.
 * @param showBackButton Si `true`, muestra el icono de retroceso.
 * @param onBackClick Callback invocado al pulsar el botón de retroceso.
 * @param onProfileClick Callback invocado al pulsar el avatar del usuario.
 * @param showProfile Si `true`, muestra el avatar del usuario.
 * @param photoUrl URL de la foto de perfil del usuario.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultTopAppBar(
    title: String = "GAMEVAULT",
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    showProfile: Boolean = true,
    photoUrl: String? = null
) {
    TopAppBar(
        title = {
            Text(
                title,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                }
            }
        },
        actions = {
            if (showProfile) {
                IconButton(onClick = onProfileClick) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        AsyncImage(
                            model = photoUrl?.ifEmpty { null } ?: "https://www.gravatar.com/avatar/00000000000000000000000000000000?d=mp&f=y",
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

/**
 * Barra de navegación inferior de la aplicación.
 *
 * Muestra tres destinos: Home, Collection y Meetings. Resalta el elemento activo
 * según la ruta indicada en [currentRoute] y notifica la selección mediante [onNavigate].
 *
 * @param currentRoute Ruta activa usada para resaltar el elemento seleccionado.
 * @param onNavigate Callback invocado con la ruta del destino seleccionado.
 *
 * @author Daniel González Molina
 */
@Composable
fun VaultNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 0.dp // Cleaner flat look
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("HOME") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "collection",
            onClick = { onNavigate("collection") },
            icon = { Icon(Icons.Default.GridView, contentDescription = "Collection") },
            label = { Text("COLLECTION") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "meetings",
            onClick = { onNavigate("meetings") },
            icon = { Icon(Icons.Default.Groups, contentDescription = "Meetings") },
            label = { Text("MEETINGS") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
    }
}
