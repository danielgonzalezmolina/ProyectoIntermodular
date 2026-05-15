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

    fun loadUserData() {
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
