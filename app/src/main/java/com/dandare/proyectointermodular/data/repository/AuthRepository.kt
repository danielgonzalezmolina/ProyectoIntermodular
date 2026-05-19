package com.dandare.proyectointermodular.data.repository

import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.data.util.AppNotificationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio de autenticación y gestión de usuarios.
 *
 * Centraliza todas las operaciones relacionadas con Firebase Authentication y
 * los documentos de usuario en Firestore: inicio de sesión, registro, gestión de
 * amistades, actualización de perfil y cambio de contraseña.
 *
 * @param auth Instancia de Firebase Authentication.
 * @param firestore Instancia de Firebase Firestore.
 * @param storage Instancia de Firebase Storage para fotos de perfil.
 * @param notificationManager Gestor de notificaciones locales.
 *
 * @author Daniel González Molina
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val notificationManager: AppNotificationManager
) {
    /** Usuario de Firebase Authentication actualmente autenticado, o `null` si no hay sesión. */
    val currentUser get() = auth.currentUser

    /**
     * Inicia sesión con correo electrónico y contraseña.
     * Requiere que el correo esté verificado; de lo contrario devuelve un fallo.
     *
     * @param email Correo electrónico del usuario.
     * @param pass Contraseña.
     * @return [Result] con `true` si el inicio de sesión es correcto.
     */
    suspend fun login(email: String, pass: String): Result<Boolean> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val user = result.user
            if (user != null && !user.isEmailVerified) {
                return Result.failure(Exception("Please verify your email before logging in. Check your inbox."))
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra una nueva cuenta con correo electrónico, contraseña y nombre de usuario.
     * Crea el documento de usuario en Firestore y envía un correo de verificación.
     *
     * @param email Correo electrónico de la nueva cuenta.
     * @param pass Contraseña elegida.
     * @param displayName Nombre de usuario visible.
     * @return [Result] con `true` si el registro es correcto.
     */
    suspend fun register(email: String, pass: String, displayName: String): Result<Boolean> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val firebaseUser = result.user ?: throw Exception("User null after registration")
            val uid = firebaseUser.uid
            
            // Send verification email
            firebaseUser.sendEmailVerification().await()
            
            val user = User(
                uid = uid,
                email = email,
                displayName = displayName,
                photoUrl = firebaseUser.photoUrl?.toString() ?: ""
            )
            
            firestore.collection("users").document(uid).set(user).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Cierra la sesión del usuario actualmente autenticado. */
    fun logout() {
        auth.signOut()
    }

    /**
     * Obtiene los datos del perfil de un usuario desde Firestore.
     *
     * @param uid UID de Firebase del usuario buscado.
     * @return Objeto [User] o `null` si no existe o se produce un error.
     */
    suspend fun getUserData(uid: String): User? {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Añade un usuario a la lista de amigos del usuario actual (sin solicitud mutua).
     *
     * @param friendUid UID del usuario a añadir como amigo.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun addFriend(friendUid: String): Result<Boolean> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(Exception("No user logged in"))
        return try {
            val userRef = firestore.collection("users").document(currentUid)
            val user = getUserData(currentUid) ?: throw Exception("User data not found")
            
            if (!user.friendsUids.contains(friendUid)) {
                val updatedFriends = user.friendsUids + friendUid
                userRef.update("friendsUids", updatedFriends).await()
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene los perfiles de los usuarios cuyo UID está en la lista proporcionada.
     *
     * @param friendsUids Lista de UIDs de amigos.
     * @return Lista de objetos [User] o lista vacía en caso de error.
     */
    suspend fun getFriends(friendsUids: List<String>): List<User> {
        return try {
            if (friendsUids.isEmpty()) return emptyList()
            val documents = firestore.collection("users")
                .whereIn("uid", friendsUids)
                .get()
                .await()
            documents.toObjects(User::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Envía una solicitud de amistad al usuario indicado añadiéndose a su lista de pendientes.
     * Muestra una notificación local al remitente como confirmación de envío.
     *
     * @param targetUid UID del usuario destinatario de la solicitud.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun sendFriendRequest(targetUid: String): Result<Boolean> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            if (targetUid == currentUid) return Result.failure(Exception("Cannot add yourself"))

            firestore.collection("users").document(targetUid)
                .update("pendingRequests", FieldValue.arrayUnion(currentUid))
                .await()
            
            notificationManager.showNotification(
                "Friend Request",
                "You have a new friend request!"
            )

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Busca usuarios por correo electrónico exacto o por prefijo de nombre de usuario.
     * Excluye al usuario actual de los resultados.
     *
     * @param query Texto de búsqueda (correo o inicio del nombre).
     * @return Lista de [User] coincidentes o lista vacía en caso de error.
     */
    suspend fun searchUsers(query: String): List<User> {
        return try {
            val currentUid = auth.currentUser?.uid
            // Note: Simple search. Real apps use Algolia/ElasticSearch for better matching.
            // We'll search by exact email or prefix of display name
            val emailResults = firestore.collection("users")
                .whereEqualTo("email", query)
                .get()
                .await()
                .toObjects(User::class.java)

            val nameResults = firestore.collection("users")
                .whereGreaterThanOrEqualTo("displayName", query)
                .whereLessThanOrEqualTo("displayName", query + "\uf8ff")
                .get()
                .await()
                .toObjects(User::class.java)

            (emailResults + nameResults)
                .distinctBy { it.uid }
                .filter { it.uid != currentUid }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Acepta una solicitud de amistad pendiente usando un batch de Firestore.
     * Añade mutuamente a ambos usuarios en sus respectivas listas de amigos y elimina la solicitud.
     *
     * @param senderUid UID del usuario que envió la solicitud.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun acceptFriendRequest(senderUid: String): Result<Boolean> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            val batch = firestore.batch()
            val currentRef = firestore.collection("users").document(currentUid)
            val senderRef = firestore.collection("users").document(senderUid)

            batch.update(currentRef, "friendsUids", FieldValue.arrayUnion(senderUid))
            batch.update(currentRef, "pendingRequests", FieldValue.arrayRemove(senderUid))
            batch.update(senderRef, "friendsUids", FieldValue.arrayUnion(currentUid))

            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Rechaza una solicitud de amistad eliminando al remitente de la lista de pendientes.
     *
     * @param senderUid UID del usuario que envió la solicitud.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun declineFriendRequest(senderUid: String): Result<Boolean> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(currentUid)
                .update("pendingRequests", FieldValue.arrayRemove(senderUid))
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el nombre de usuario visible en Firestore.
     *
     * @param newName Nuevo nombre de usuario.
     * @return [Result] con `true` si la actualización es correcta.
     */
    suspend fun updateDisplayName(newName: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("displayName", newName).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza la biografía del usuario en Firestore.
     *
     * @param newBio Nuevo texto de presentación.
     * @return [Result] con `true` si la actualización es correcta.
     */
    suspend fun updateBio(newBio: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("bio", newBio).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el género del usuario en Firestore.
     *
     * @param newGender Nuevo valor de género.
     * @return [Result] con `true` si la actualización es correcta.
     */
    suspend fun updateGender(newGender: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("gender", newGender).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sube una imagen de perfil a Firebase Storage y actualiza la URL en Firestore.
     *
     * @param uri URI de la imagen a subir.
     * @return [Result] con la URL pública de descarga si la subida es correcta.
     */
    suspend fun uploadProfilePicture(uri: android.net.Uri): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            val ref = storage.reference.child("profile_pictures/$uid.jpg")
            ref.putFile(uri).await()
            val url = ref.downloadUrl.await().toString()
            firestore.collection("users").document(uid).update("photoUrl", url).await()
            Result.success(url)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza directamente la URL de la foto de perfil en Firestore sin subir ningún archivo.
     *
     * @param newUrl Nueva URL de la foto de perfil.
     * @return [Result] con `true` si la actualización es correcta.
     */
    suspend fun updatePhotoUrl(newUrl: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("photoUrl", newUrl).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cambia la contraseña de la cuenta de Firebase Authentication del usuario actual.
     *
     * @param newPass Nueva contraseña.
     * @return [Result] con `true` si el cambio es correcto.
     */
    suspend fun updatePassword(newPass: String): Result<Boolean> {
        return try {
            auth.currentUser?.updatePassword(newPass)?.await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Reenvía el correo de verificación al usuario actualmente autenticado.
     *
     * @return [Result] con `true` si el correo se envía correctamente.
     */
    suspend fun resendVerificationEmail(): Result<Boolean> {
        return try {
            auth.currentUser?.sendEmailVerification()?.await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Recarga el estado del usuario desde Firebase y comprueba si el correo está verificado.
     *
     * @return `true` si el correo ha sido verificado, `false` en caso contrario o si hay error.
     */
    suspend fun checkVerificationStatus(): Boolean {
        return try {
            auth.currentUser?.reload()?.await()
            auth.currentUser?.isEmailVerified ?: false
        } catch (e: Exception) {
            false
        }
    }
}
