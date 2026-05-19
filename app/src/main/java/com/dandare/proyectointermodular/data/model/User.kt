package com.dandare.proyectointermodular.data.model

/**
 * Modelo de datos que representa a un usuario registrado en la aplicación.
 *
 * Se sincroniza con el documento del usuario en la colección `users` de Firebase Firestore.
 * Los valores por defecto vacíos permiten la deserialización directa desde Firestore.
 *
 * @property uid Identificador único del usuario en Firebase Authentication.
 * @property email Correo electrónico de la cuenta.
 * @property displayName Nombre de usuario visible públicamente.
 * @property photoUrl URL de la foto de perfil (almacenada en Firebase Storage).
 * @property bio Texto de presentación del usuario.
 * @property gender Género indicado por el usuario.
 * @property friendsUids Lista de UIDs de los amigos aceptados.
 * @property pendingRequests Lista de UIDs de usuarios con solicitud de amistad pendiente.
 *
 * @author Daniel González Molina
 */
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
