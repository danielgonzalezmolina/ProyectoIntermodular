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

@Singleton
class MeetingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val notificationManager: AppNotificationManager
) {
    private val meetingsCollection = firestore.collection("meetings")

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

    suspend fun getMeetingById(id: String): Meeting? {
        return try {
            val document = meetingsCollection.document(id).get().await()
            document.toObject(Meeting::class.java)
        } catch (e: Exception) {
            null
        }
    }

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

    suspend fun updateMeeting(meeting: Meeting): Result<Boolean> {
        return try {
            meetingsCollection.document(meeting.id).set(meeting).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMeetingById(id: String): Result<Boolean> {
        return updateMeetingStatus(id, MeetingStatus.DELETED)
    }
}
