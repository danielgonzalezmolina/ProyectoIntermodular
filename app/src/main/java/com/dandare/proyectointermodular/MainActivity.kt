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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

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
