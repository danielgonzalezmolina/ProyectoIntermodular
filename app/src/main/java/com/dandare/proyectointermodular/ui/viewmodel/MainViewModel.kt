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
 * ViewModel compartido por la pantalla principal del paginador (MainPagerScreen).
 *
 * Carga los datos del usuario autenticado al inicializarse y los expone
 * para que las pantallas hijas puedan acceder al perfil sin solicitudes adicionales.
 *
 * @param repository Repositorio de autenticación y datos de usuario.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    /** Datos del usuario actualmente autenticado. */
    var userData by mutableStateOf<User?>(null)

    init {
        loadUserData()
    }

    /** Carga los datos del usuario autenticado desde Firestore. */
    fun loadUserData() {
        val uid = repository.currentUser?.uid ?: return
        viewModelScope.launch {
            userData = repository.getUserData(uid)
        }
    }
}
