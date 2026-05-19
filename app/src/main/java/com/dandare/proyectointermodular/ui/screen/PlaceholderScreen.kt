package com.dandare.proyectointermodular.ui.screen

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.dandare.proyectointermodular.ui.components.common.VaultNavigationBar
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import androidx.compose.material3.Scaffold

/**
 * Pantalla genérica de marcador de posición para secciones en desarrollo.
 *
 * Muestra la barra superior con el título indicado, la barra de navegación inferior
 * y delega el contenido a [ProyectoRevisionScreen].
 *
 * @param title Título que se muestra en la barra superior y se usa para resaltar la
 *   pestaña activa en la barra de navegación.
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param onNavigate Callback genérico de navegación por ruta.
 * @param onProfileClick Callback para navegar al perfil del usuario.
 *
 * @author Daniel González Molina
 */
@Composable
fun PlaceholderScreen(
    title: String,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = title,
                showBackButton = true,
                onBackClick = onNavigateBack,
                onProfileClick = onProfileClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            VaultNavigationBar(
                currentRoute = title.lowercase(),
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        ProyectoRevisionScreen(modifier = Modifier.padding(innerPadding))
    }
}

/**
 * Contenido de la pantalla de revisión del proyecto.
 *
 * Muestra el estado actual del desarrollo, una descripción de los módulos en
 * proceso de definición y un mensaje de próximas actualizaciones.
 *
 * @param modifier Modificador opcional de Compose.
 *
 * @author Daniel González Molina
 */
@Composable
fun ProyectoRevisionScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "APLICACIÓN COLECCIONISMO",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Estado del Proyecto",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Esta aplicación se encuentra en desarrollo y todavía no cuenta con ninguna funcionalidad. Actualmente estoy diseñando la interfaz y la identidad de la aplicación, así como el nombre.",
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )

                Text(
                    text = "Cambios próximamente en el GitHub.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Text(
            text = "Módulos en fase de definición:",
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModuloItem(modifier = Modifier.weight(1f), titulo = "Colección", emoji = "📦")
            ModuloItem(modifier = Modifier.weight(1f), titulo = "Social", emoji = "👥")
            ModuloItem(modifier = Modifier.weight(1f), titulo = "Eventos", emoji = "📍")
        }
    }
}

@Composable
fun ModuloItem(modifier: Modifier, titulo: String, emoji: String) {
    Box(
        modifier = modifier
            .height(110.dp)
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}