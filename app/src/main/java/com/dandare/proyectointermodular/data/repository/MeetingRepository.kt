package com.dandare.proyectointermodular.data.repository

import com.dandare.proyectointermodular.data.model.Meeting
import com.dandare.proyectointermodular.data.model.MeetingStatus
import com.dandare.proyectointermodular.data.util.AppNotificationManager
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio que gestiona las operaciones de quedadas en Firebase Firestore.
 *
 * Proporciona flujos reactivos en tiempo real mediante listeners de Firestore
 * y operaciones de escritura asíncronas para crear, actualizar y eliminar quedadas.
 * El borrado es lógico (cambia el estado a [MeetingStatus.DELETED]) en lugar de físico.
 *
 * @param firestore Instancia de Firebase Firestore.
 * @param notificationManager Gestor de notificaciones locales para avisos de invitación.
 *
 * @author Daniel González Molina
 */
@Singleton
class MeetingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val notificationManager: AppNotificationManager
) {
    /** Referencia a la colección `meetings` en Firestore. */
    private val meetingsCollection = firestore.collection("meetings")

    /**
     * Obtiene en tiempo real todas las quedadas que no están marcadas como eliminadas.
     *
     * @return Flujo reactivo con la lista de [Meeting] actualizada en tiempo real.
     */
    fun getAllMeetings(): Flow<List<Meeting>> = callbackFlow {
        val subscription = try {
            meetingsCollection
                .whereNotEqualTo("status", "DELETED")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("MeetingRepository", "getAllMeetings error: ${error.code}. Check Firestore rules for 'meetings' collection.", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val meetings = snapshot.toObjects(Meeting::class.java)
                        trySend(meetings)
                    }
                }
        } catch (e: Exception) {
            android.util.Log.e("MeetingRepository", "Error starting getAllMeetings listener", e)
            trySend(emptyList())
            null
        }
        awaitClose { subscription?.remove() }
    }

    /**
     * Observa en tiempo real los cambios de una quedada concreta.
     *
     * @param id ID del documento de la quedada en Firestore.
     * @return Flujo reactivo con la [Meeting] actualizada o `null` si no existe.
     */
    fun getMeetingFlow(id: String): Flow<Meeting?> = callbackFlow {
        val subscription = try {
            meetingsCollection.document(id)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("MeetingRepository", "getMeetingFlow error for id $id", error)
                        trySend(null)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        trySend(snapshot.toObject(Meeting::class.java))
                    } else if (snapshot != null && !snapshot.exists()) {
                        trySend(null)
                    }
                }
        } catch (e: Exception) {
            android.util.Log.e("MeetingRepository", "Error starting getMeetingFlow listener for id $id", e)
            trySend(null)
            null
        }
        awaitClose { subscription?.remove() }
    }

    /**
     * Obtiene una quedada puntualmente (una sola lectura) por su ID.
     *
     * @param id ID del documento en Firestore.
     * @return La [Meeting] encontrada o `null` si no existe o hay un error.
     */
    suspend fun getMeetingById(id: String): Meeting? {
        return try {
            val document = meetingsCollection.document(id).get().await()
            document.toObject(Meeting::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Crea una nueva quedada en Firestore asignándole un ID único.
     * Muestra una notificación local si se han invitado amigos.
     *
     * @param meeting Objeto [Meeting] con los datos del nuevo evento.
     * @return [Result] con el ID del documento creado.
     */
    suspend fun createMeeting(meeting: Meeting): Result<String> {
        return try {
            val docRef = meetingsCollection.document()
            val meetingWithId = meeting.copy(id = docRef.id)
            docRef.set(meetingWithId).await()
            
            // Notify invited friends
            if (meeting.invitedFriendsUids.isNotEmpty()) {
                notificationManager.showNotification(
                    "Meeting Invitation",
                    "You've been invited to: ${meeting.title}"
                )
            }

            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Añade al usuario a la lista de participantes e incrementa los slots ocupados.
     *
     * @param meetingId ID de la quedada.
     * @param userUid UID del usuario que se une.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun joinMeeting(meetingId: String, userUid: String): Result<Boolean> {
        return try {
            meetingsCollection.document(meetingId)
                .update(
                    "participantUids", FieldValue.arrayUnion(userUid),
                    "filledSlots", FieldValue.increment(1)
                )
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina al usuario de la lista de participantes y decrementa los slots ocupados.
     *
     * @param meetingId ID de la quedada.
     * @param userUid UID del usuario que abandona.
     * @return [Result] con `true` si la operación es correcta.
     */
    suspend fun leaveMeeting(meetingId: String, userUid: String): Result<Boolean> {
        return try {
            meetingsCollection.document(meetingId)
                .update(
                    "participantUids", FieldValue.arrayRemove(userUid),
                    "filledSlots", FieldValue.increment(-1)
                )
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el estado de una quedada en Firestore.
     *
     * @param meetingId ID de la quedada.
     * @param status Nuevo estado [MeetingStatus].
     * @return [Result] con `true` si la actualización es correcta.
     */
    suspend fun updateMeetingStatus(meetingId: String, status: MeetingStatus): Result<Boolean> {
        return try {
            meetingsCollection.document(meetingId)
                .update("status", status.name)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sobreescribe completamente el documento de una quedada en Firestore.
     *
     * @param meeting Objeto [Meeting] actualizado con todos sus campos.
     * @return [Result] con `true` si la escritura es correcta.
     */
    suspend fun updateMeeting(meeting: Meeting): Result<Boolean> {
        return try {
            meetingsCollection.document(meeting.id).set(meeting).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Realiza un borrado lógico de la quedada cambiando su estado a [MeetingStatus.DELETED].
     *
     * @param id ID de la quedada a eliminar.
     * @return [Result] con `true` si el borrado lógico es correcto.
     */
    suspend fun deleteMeetingById(id: String): Result<Boolean> {
        return updateMeetingStatus(id, MeetingStatus.DELETED)
    }
}
