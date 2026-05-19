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
 * ViewModel que gestiona el estado de la pantalla de perfil del usuario.
 *
 * Carga los datos del usuario autenticado y ofrece operaciones de cierre
 * de sesión y actualización del nombre de pantalla.
 *
 * @param repository Repositorio de autenticación y datos de usuario.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    /** Datos del usuario actualmente autenticado. */
    var userData by mutableStateOf<User?>(null)
    /** `true` mientras se está realizando una operación asíncrona. */
    var isLoading by mutableStateOf(false)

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

    /** Cierra la sesión del usuario autenticado. */
    fun logout() {
        repository.logout()
    }

    /**
     * Actualiza el nombre de pantalla del usuario autenticado.
     * @param newName Nuevo nombre de pantalla.
     */
    fun updateName(newName: String) {
        viewModelScope.launch {
            val result = repository.updateDisplayName(newName)
            if (result.isSuccess) loadUserData()
        }
    }
}
