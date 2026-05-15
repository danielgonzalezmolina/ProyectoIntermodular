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

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val notificationManager: AppNotificationManager
) {
    val currentUser get() = auth.currentUser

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

    fun logout() {
        auth.signOut()
    }

    suspend fun getUserData(uid: String): User? {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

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

    suspend fun updateDisplayName(newName: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("displayName", newName).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBio(newBio: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("bio", newBio).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGender(newGender: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("gender", newGender).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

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

    suspend fun updatePhotoUrl(newUrl: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid).update("photoUrl", newUrl).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePassword(newPass: String): Result<Boolean> {
        return try {
            auth.currentUser?.updatePassword(newPass)?.await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendVerificationEmail(): Result<Boolean> {
        return try {
            auth.currentUser?.sendEmailVerification()?.await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkVerificationStatus(): Boolean {
        return try {
            auth.currentUser?.reload()?.await()
            auth.currentUser?.isEmailVerified ?: false
        } catch (e: Exception) {
            false
        }
    }
}
