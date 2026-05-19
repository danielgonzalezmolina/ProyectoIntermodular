package com.dandare.proyectointermodular

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dandare.proyectointermodular.data.repository.AuthRepository
import com.dandare.proyectointermodular.ui.navigation.AppNavigation
import com.dandare.proyectointermodular.ui.navigation.Screen
import com.dandare.proyectointermodular.ui.theme.ProyectoIntermodularTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Actividad principal y único punto de entrada de la aplicación.
 *
 * Determina el destino inicial de navegación según el estado de autenticación del usuario:
 * si ya tiene sesión activa navega a la pantalla principal, en caso contrario al login.
 * Utiliza Jetpack Compose como sistema de UI y Hilt para la inyección de dependencias.
 *
 * @author Daniel González Molina
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** Repositorio de autenticación inyectado para comprobar la sesión activa. */
    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val startDestination = if (authRepository.currentUser != null) {
            "main?page=0"
        } else {
            Screen.Login.route
        }

        setContent {
            ProyectoIntermodularTheme {
                AppNavigation(startDestination = startDestination)
            }
        }
    }
}
