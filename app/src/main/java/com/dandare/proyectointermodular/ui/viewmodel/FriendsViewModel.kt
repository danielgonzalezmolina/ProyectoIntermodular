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
 * ViewModel que gestiona el estado de la pantalla de amigos.
 *
 * Carga la lista de amigos y solicitudes pendientes, permite buscar nuevos usuarios
 * y gestiona las acciones de enviar, aceptar y rechazar solicitudes de amistad.
 * La búsqueda se activa automáticamente cuando la consulta tiene al menos 3 caracteres.
 *
 * @param repository Repositorio de autenticación y datos de usuario.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    /** Lista de amigos del usuario actual. */
    var friends by mutableStateOf<List<User>>(emptyList())
    /** Lista de usuarios con solicitudes de amistad pendientes de respuesta. */
    var pendingRequests by mutableStateOf<List<User>>(emptyList())
    /** Resultados de la búsqueda de usuarios. */
    var searchResults by mutableStateOf<List<User>>(emptyList())
    /** `true` mientras se carga la lista de amigos o solicitudes. */
    var isLoading by mutableStateOf(false)
    /** `true` mientras se realiza una búsqueda de usuarios. */
    var isSearching by mutableStateOf(false)
    /** Texto de búsqueda de usuarios. */
    var searchQuery by mutableStateOf("")
    /** Mensaje informativo o de error para el usuario. */
    var message by mutableStateOf<String?>(null)

    init {
        loadData()
    }

    /** Carga la lista de amigos y solicitudes pendientes del usuario autenticado. */
    fun loadData() {
        val uid = repository.currentUser?.uid ?: return
        viewModelScope.launch {
            isLoading = true
            val userData = repository.getUserData(uid)
            if (userData != null) {
                friends = repository.getFriends(userData.friendsUids)
                pendingRequests = repository.getFriends(userData.pendingRequests)
            }
            isLoading = false
        }
    }

    /**
     * Actualiza el texto de búsqueda y lanza la búsqueda si tiene al menos 3 caracteres.
     * @param newQuery Nuevo texto de búsqueda.
     */
    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        if (newQuery.length >= 3) {
            performSearch(newQuery)
        } else {
            searchResults = emptyList()
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            isSearching = true
            searchResults = repository.searchUsers(query)
            isSearching = false
        }
    }

    /**
     * Envía una solicitud de amistad al usuario con el UID indicado.
     * @param targetUid UID del usuario destinatario.
     */
    fun sendRequest(targetUid: String) {
        viewModelScope.launch {
            val result = repository.sendFriendRequest(targetUid)
            message = if (result.isSuccess) "Request sent!" else result.exceptionOrNull()?.message
        }
    }

    /**
     * Acepta la solicitud de amistad del usuario con el UID indicado.
     * @param senderUid UID del usuario que envió la solicitud.
     */
    fun acceptRequest(senderUid: String) {
        viewModelScope.launch {
            val result = repository.acceptFriendRequest(senderUid)
            if (result.isSuccess) loadData()
        }
    }

    /**
     * Rechaza la solicitud de amistad del usuario con el UID indicado.
     * @param senderUid UID del usuario que envió la solicitud.
     */
    fun declineRequest(senderUid: String) {
        viewModelScope.launch {
            val result = repository.declineFriendRequest(senderUid)
            if (result.isSuccess) loadData()
        }
    }
}
