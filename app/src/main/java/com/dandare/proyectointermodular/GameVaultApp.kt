package com.dandare.proyectointermodular

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase de aplicación principal de GameVault.
 *
 * Punto de entrada de Hilt para la inyección de dependencias en toda la aplicación.
 * Debe declararse en el AndroidManifest como `android:name`.
 *
 * @author Daniel González Molina
 */
@HiltAndroidApp
class GameVaultApp : Application()
