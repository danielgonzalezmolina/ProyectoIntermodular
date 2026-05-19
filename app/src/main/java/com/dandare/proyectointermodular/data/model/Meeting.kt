package com.dandare.proyectointermodular.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.text.SimpleDateFormat
import java.util.Locale

enum class MeetingStatus {
    SCHEDULED, CANCELLED, DELETED, COMMENCED, FINALIZED
}

data class Meeting(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "", // From Firestore
    val time: String = "", // From Firestore
    val location: String = "",
    val imageUrl: String = "",
    
    @get:PropertyName("virtual")
    val isVirtual: Boolean = false,
    
    val status: MeetingStatus = MeetingStatus.SCHEDULED,
    val gameIds: List<Long> = emptyList(), // Firestore uses int64
    val hostUid: String = "",
    val invitedFriendsUids: List<String> = emptyList(),
    val participantUids: List<String> = emptyList(),
    val totalSlots: Int = 4,
    val filledSlots: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    // Helper to bridge your string date/time to the Long timestamp used in UI logic
    @Exclude
    fun calculateEventTimestamp(): Long = try {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        // Assuming your date looks like "May 20, 2024" and time "18:00"
        sdf.parse("$date $time")?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}
