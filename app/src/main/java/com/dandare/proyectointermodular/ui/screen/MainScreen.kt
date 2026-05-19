package com.dandare.proyectointermodular.ui.screen

import androidx.compose.runtime.Composable
import com.dandare.proyectointermodular.ui.navigation.AppNavigation

/**
 * Composable raíz de la aplicación.
 *
 * Actúa como punto de entrada del árbol de Composables y delega toda la
 * estructura de navegación a [AppNavigation].
 *
 * @author Daniel González Molina
 */
@Composable
fun MainScreen() {
    AppNavigation()
}
