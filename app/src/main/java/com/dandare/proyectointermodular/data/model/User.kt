package com.dandare.proyectointermodular.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val gender: String = "",
    val friendsUids: List<String> = emptyList(),
    val pendingRequests: List<String> = emptyList()
)
