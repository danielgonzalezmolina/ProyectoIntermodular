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

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    var friends by mutableStateOf<List<User>>(emptyList())
    var pendingRequests by mutableStateOf<List<User>>(emptyList())
    var isLoading by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var message by mutableStateOf<String?>(null)

    init {
        loadData()
    }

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

    fun sendRequest() {
        if (searchQuery.isBlank()) return
        viewModelScope.launch {
            val result = repository.sendFriendRequest(searchQuery)
            message = if (result.isSuccess) "Request sent!" else result.exceptionOrNull()?.message
            searchQuery = ""
        }
    }

    fun acceptRequest(senderUid: String) {
        viewModelScope.launch {
            val result = repository.acceptFriendRequest(senderUid)
            if (result.isSuccess) loadData()
        }
    }

    fun declineRequest(senderUid: String) {
        viewModelScope.launch {
            val result = repository.declineFriendRequest(senderUid)
            if (result.isSuccess) loadData()
        }
    }
}
