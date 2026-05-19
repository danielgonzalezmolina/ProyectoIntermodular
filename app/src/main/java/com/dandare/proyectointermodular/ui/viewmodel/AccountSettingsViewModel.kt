package com.dandare.proyectointermodular.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado de la pantalla de configuración de cuenta.
 *
 * Permite al usuario actualizar su nombre, biografía, género, foto de perfil
 * y contraseña. Todas las operaciones actualizan [message] con confirmación o
 * con el mensaje de error recibido.
 *
 * @param repository Repositorio de autenticación y datos de usuario.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class AccountSettingsViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    /** Datos del usuario actualmente autenticado. */
    var userData by mutableStateOf<User?>(null)
    /** `true` mientras se ejecuta una operación asíncrona. */
    var isLoading by mutableStateOf(false)
    /** Mensaje informativo o de error para el usuario. */
    var message by mutableStateOf<String?>(null)

    init {
        loadUserData()
    }

    /** Carga los datos del usuario autenticado desde Firestore. */
    fun loadUserData() {
        val uid = repository.currentUser?.uid ?: return
        viewModelScope.launch {
            isLoading = true
            userData = repository.getUserData(uid)
            isLoading = false
        }
    }

    /**
     * Actualiza el nombre de pantalla del usuario autenticado.
     * @param newName Nuevo nombre de pantalla.
     */
    fun updateName(newName: String) {
        viewModelScope.launch {
            val result = repository.updateDisplayName(newName)
            if (result.isSuccess) {
                message = "Name updated successfully"
                loadUserData()
            } else {
                message = result.exceptionOrNull()?.message
            }
        }
    }

    /**
     * Actualiza la biografía del usuario autenticado.
     * @param newBio Nueva biografía.
     */
    fun updateBio(newBio: String) {
        viewModelScope.launch {
            val result = repository.updateBio(newBio)
            if (result.isSuccess) {
                message = "Bio updated successfully"
                loadUserData()
            } else {
                message = result.exceptionOrNull()?.message
            }
        }
    }

    /**
     * Actualiza el género del usuario autenticado.
     * @param newGender Nuevo valor de género.
     */
    fun updateGender(newGender: String) {
        viewModelScope.launch {
            val result = repository.updateGender(newGender)
            if (result.isSuccess) {
                message = "Gender updated successfully"
                loadUserData()
            } else {
                message = result.exceptionOrNull()?.message
            }
        }
    }

    /**
     * Sube una nueva foto de perfil a Firebase Storage y actualiza la URL en Firestore.
     * @param uri URI de la imagen seleccionada por el usuario.
     */
    fun uploadPhoto(uri: android.net.Uri) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.uploadProfilePicture(uri)
            if (result.isSuccess) {
                message = "Photo uploaded successfully"
                loadUserData()
            } else {
                message = result.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }

    /**
     * Actualiza la URL de la foto de perfil directamente.
     * @param newUrl Nueva URL de la imagen de perfil.
     */
    fun updatePhoto(newUrl: String) {
        viewModelScope.launch {
            val result = repository.updatePhotoUrl(newUrl)
            if (result.isSuccess) {
                message = "Photo updated successfully"
                loadUserData()
            } else {
                message = result.exceptionOrNull()?.message
            }
        }
    }

    /**
     * Actualiza la contraseña del usuario autenticado.
     * @param newPass Nueva contraseña en texto plano.
     */
    fun updatePassword(newPass: String) {
        viewModelScope.launch {
            val result = repository.updatePassword(newPass)
            if (result.isSuccess) {
                message = "Password updated successfully"
            } else {
                message = result.exceptionOrNull()?.message
            }
        }
    }
}
