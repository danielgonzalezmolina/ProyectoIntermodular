package com.dandare.proyectointermodular.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado de la pantalla de inicio de sesión y registro.
 *
 * Coordina las operaciones de autenticación con [AuthRepository] y expone el estado
 * de la UI mediante propiedades Compose observables (Compose State).
 *
 * @param repository Repositorio de autenticación.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    /** Correo electrónico introducido por el usuario. */
    var email by mutableStateOf("")
    /** Contraseña introducida por el usuario. */
    var password by mutableStateOf("")
    /** Nombre de usuario para el registro. */
    var displayName by mutableStateOf("")
    /** Indica si hay una operación asíncrona en curso. */
    var isLoading by mutableStateOf(false)
    /** Mensaje de error a mostrar al usuario, o `null` si no hay error. */
    var errorMessage by mutableStateOf<String?>(null)
    /** `true` cuando la autenticación se ha completado con éxito. */
    var isSuccess by mutableStateOf(false)
    /** `true` cuando se deben mostrar las opciones de verificación de correo. */
    var showVerificationOptions by mutableStateOf(false)

    /**
     * Inicia el proceso de inicio de sesión con las credenciales actuales.
     * Actualiza [isSuccess] o [errorMessage] según el resultado.
     */
    fun onLoginClick() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            showVerificationOptions = false
            val result = repository.login(email, password)
            if (result.isSuccess) {
                isSuccess = true
            } else {
                val error = result.exceptionOrNull()
                errorMessage = error?.message
                if (errorMessage?.contains("verify", ignoreCase = true) == true) {
                    showVerificationOptions = true
                }
            }
            isLoading = false
        }
    }

    /**
     * Reenvía el correo de verificación al usuario autenticado actualmente.
     * Actualiza [errorMessage] con confirmación o con el error recibido.
     */
    fun onResendEmail() {
        viewModelScope.launch {
            isLoading = true
            val result = repository.resendVerificationEmail()
            errorMessage = if (result.isSuccess) {
                "Verification email sent again. Check your inbox."
            } else {
                result.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }

    /**
     * Comprueba si el usuario ha verificado su correo electrónico.
     * Si la verificación es correcta, actualiza [isSuccess]; de lo contrario, informa en [errorMessage].
     */
    fun onCheckVerificationStatus() {
        viewModelScope.launch {
            isLoading = true
            if (repository.checkVerificationStatus()) {
                isSuccess = true
            } else {
                errorMessage = "Still not verified. Please check your email."
            }
            isLoading = false
        }
    }

    /**
     * Inicia el proceso de registro con los datos actuales de [email], [password] y [displayName].
     * Si el registro es exitoso, muestra instrucciones de verificación; en caso contrario, informa el error.
     */
    fun onRegisterClick() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            showVerificationOptions = false
            val result = repository.register(email, password, displayName)
            if (result.isSuccess) {
                errorMessage = "Account created! Please verify your email before logging in."
                showVerificationOptions = true
            } else {
                errorMessage = result.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }
}
