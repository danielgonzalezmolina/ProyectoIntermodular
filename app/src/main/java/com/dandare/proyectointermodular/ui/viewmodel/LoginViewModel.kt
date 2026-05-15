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

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var displayName by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)
    var showVerificationOptions by mutableStateOf(false)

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
