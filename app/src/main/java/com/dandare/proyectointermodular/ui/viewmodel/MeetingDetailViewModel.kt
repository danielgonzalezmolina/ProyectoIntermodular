package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.model.Meeting
import com.dandare.proyectointermodular.data.model.MeetingStatus
import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.data.repository.AuthRepository
import com.dandare.proyectointermodular.data.repository.CollectionRepository
import com.dandare.proyectointermodular.data.repository.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MeetingDetailViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val collectionRepository: CollectionRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: String? = savedStateHandle["meetingId"]

    private val _meeting = MutableStateFlow<Meeting?>(null)
    val meeting = _meeting.asStateFlow()

    private val _queuedGames = MutableStateFlow<List<CollectionItem>>(emptyList())
    val queuedGames = _queuedGames.asStateFlow()

    private val _isJoining = MutableStateFlow(false)
    val isJoining = _isJoining.asStateFlow()

    private val _participants = MutableStateFlow<List<User>>(emptyList())
    val participants = _participants.asStateFlow()

    val currentUserUid = authRepository.currentUser?.uid
    private var hasAutoCommenced = false

    init {
        observeMeeting()
    }

    private fun observeMeeting() {
        meetingId?.let { id ->
            viewModelScope.launch {
                meetingRepository.getMeetingFlow(id).collectLatest { foundMeeting ->
                    _meeting.value = foundMeeting
                    
                    foundMeeting?.gameIds?.let { ids ->
                        val games = ids.mapNotNull { collectionRepository.getItemById(it) }
                        _queuedGames.value = games
                    }

                    foundMeeting?.participantUids?.let { uids ->
                        val users = uids.mapNotNull { authRepository.getUserData(it) }
                        _participants.value = users
                    }

                    // Auto-commence logic
                    if (foundMeeting != null && !hasAutoCommenced && foundMeeting.status == MeetingStatus.SCHEDULED) {
                        if (System.currentTimeMillis() >= foundMeeting.eventTimestamp) {
                            hasAutoCommenced = true
                            updateStatus(MeetingStatus.COMMENCED)
                        }
                    }
                }
            }
        }
    }

    fun loadMeeting() {
        // Redundant with observeMeeting but keeping for compatibility if called elsewhere
        observeMeeting()
    }

    fun toggleAttendance() {
        val uid = currentUserUid ?: return
        val mid = meetingId ?: return
        val isParticipant = _meeting.value?.participantUids?.contains(uid) == true

        viewModelScope.launch {
            _isJoining.value = true
            val result = if (isParticipant) {
                meetingRepository.leaveMeeting(mid, uid)
            } else {
                meetingRepository.joinMeeting(mid, uid)
            }
            if (result.isSuccess) {
                loadMeeting()
            }
            _isJoining.value = false
        }
    }

    fun updateStatus(newStatus: MeetingStatus) {
        val mid = meetingId ?: return
        viewModelScope.launch {
            val result = meetingRepository.updateMeetingStatus(mid, newStatus)
            if (result.isSuccess) {
                loadMeeting()
            }
        }
    }

    fun softDelete() {
        val mid = meetingId ?: return
        viewModelScope.launch {
            val result = meetingRepository.deleteMeetingById(mid)
            if (result.isSuccess) {
                // Handle navigation back in UI or signal completion
            }
        }
    }
}
