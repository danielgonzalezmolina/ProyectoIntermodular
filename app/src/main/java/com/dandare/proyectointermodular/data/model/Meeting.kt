package com.dandare.proyectointermodular.data.model

enum class MeetingStatus {
    SCHEDULED, CANCELLED, DELETED, COMMENCED, FINALIZED
}

data class Meeting(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val eventTimestamp: Long = 0L,
    val location: String = "",
    val imageUrl: String = "",
    val isVirtual: Boolean = false,
    val status: MeetingStatus = MeetingStatus.SCHEDULED,
    val gameIds: List<Int> = emptyList(), // Local game IDs
    val hostUid: String = "",
    val invitedFriendsUids: List<String> = emptyList(),
    val participantUids: List<String> = emptyList(),
    val totalSlots: Int = 4,
    val createdAt: Long = System.currentTimeMillis()
) {
    val filledSlots: Int get() = participantUids.size
}
