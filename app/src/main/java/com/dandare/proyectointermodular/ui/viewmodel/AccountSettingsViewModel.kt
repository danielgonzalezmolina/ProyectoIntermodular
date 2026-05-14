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
class AccountSettingsViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    var userData by mutableStateOf<User?>(null)
    var isLoading by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    init {
        loadUserData()
    }

    private fun loadUserData() {
        val uid = repository.currentUser?.uid ?: return
        viewModelScope.launch {
            isLoading = true
            userData = repository.getUserData(uid)
            isLoading = false
        }
    }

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
