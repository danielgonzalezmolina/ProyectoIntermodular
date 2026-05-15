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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HostMeetingViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val collectionRepository: CollectionRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: String? = savedStateHandle["meetingId"]

    private val _currentStep = MutableStateFlow(0)
    val currentStep = _currentStep.asStateFlow()

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _eventTimestamp = MutableStateFlow(System.currentTimeMillis())
    val eventTimestamp = _eventTimestamp.asStateFlow()

    private val _location = MutableStateFlow("")
    val location = _location.asStateFlow()

    private val _selectedGameIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedGameIds = _selectedGameIds.asStateFlow()

    private val _selectedFriendUids = MutableStateFlow<Set<String>>(emptySet())
    val selectedFriendUids = _selectedFriendUids.asStateFlow()

    private val _totalSlots = MutableStateFlow(4)
    val totalSlots = _totalSlots.asStateFlow()

    private val _friends = MutableStateFlow<List<User>>(emptyList())
    val friends = _friends.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved = _isSaved.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val availableGames: StateFlow<List<CollectionItem>> = collectionRepository.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadFriends()
        loadExistingMeeting()
    }

    private fun loadFriends() {
        val currentUid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            val userData = authRepository.getUserData(currentUid)
            if (userData != null) {
                _friends.value = authRepository.getFriends(userData.friendsUids)
            }
        }
    }

    private fun loadExistingMeeting() {
        meetingId?.let { id ->
            viewModelScope.launch {
                _isLoading.value = true
                val meeting = meetingRepository.getMeetingById(id)
                meeting?.let {
                    _title.value = it.title
                    _description.value = it.description
                    _eventTimestamp.value = it.eventTimestamp
                    _location.value = it.location
                    _selectedGameIds.value = it.gameIds.toSet()
                    _selectedFriendUids.value = it.invitedFriendsUids.toSet()
                    _totalSlots.value = it.totalSlots
                }
                _isLoading.value = false
            }
        }
    }

    fun onTitleChange(value: String) { _title.value = value }
    fun onDescriptionChange(value: String) { _description.value = value }
    fun onLocationChange(value: String) { _location.value = value }
    fun onTotalSlotsChange(value: Int) { _totalSlots.value = value }

    fun onEventTimestampChange(value: Long) {
        _eventTimestamp.value = value
    }

    fun nextStep() {
        if (_currentStep.value < 3) {
            _currentStep.value += 1
        }
    }

    fun previousStep() {
        if (_currentStep.value > 0) {
            _currentStep.value -= 1
        }
    }

    fun toggleGameSelection(gameId: Int) {
        val current = _selectedGameIds.value
        _selectedGameIds.value = if (gameId in current) current - gameId else current + gameId
    }

    fun toggleFriendSelection(uid: String) {
        val current = _selectedFriendUids.value
        _selectedFriendUids.value = if (uid in current) current - uid else current + uid
    }

    fun finalizeSetup() {
        if (_title.value.isBlank()) return
        val hostUid = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _isLoading.value = true
            
            // Get the image of the first selected game to use as meeting image
            var meetingImageUrl = "https://images.unsplash.com/photo-1611891487122-207579d67d98?q=80&w=2070&auto=format&fit=crop"
            if (_selectedGameIds.value.isNotEmpty()) {
                val firstGameId = _selectedGameIds.value.first()
                val game = collectionRepository.getItemById(firstGameId)
                if (game?.imageUrl != null && game.imageUrl.isNotBlank()) {
                    meetingImageUrl = game.imageUrl
                }
            }

            val meeting = Meeting(
                id = meetingId ?: "",
                title = _title.value,
                description = _description.value,
                eventTimestamp = _eventTimestamp.value,
                location = _location.value,
                imageUrl = meetingImageUrl,
                status = if (meetingId != null) {
                    // Preserve status if editing, but handle auto-commence if time passed
                    if (System.currentTimeMillis() >= _eventTimestamp.value) MeetingStatus.COMMENCED else MeetingStatus.SCHEDULED
                } else MeetingStatus.SCHEDULED,
                gameIds = _selectedGameIds.value.toList(),
                hostUid = hostUid,
                invitedFriendsUids = _selectedFriendUids.value.toList(),
                participantUids = if (meetingId == null) listOf(hostUid) else emptyList(), // participants handled differently in update if needed
                totalSlots = _totalSlots.value
            )
            
            val result = if (meetingId == null) {
                meetingRepository.createMeeting(meeting)
            } else {
                // If editing, we might want to keep the existing participant list
                val existing = meetingRepository.getMeetingById(meetingId)
                val updatedMeeting = meeting.copy(
                    participantUids = existing?.participantUids ?: listOf(hostUid),
                    status = existing?.status ?: meeting.status
                )
                meetingRepository.updateMeeting(updatedMeeting)
                Result.success(meetingId)
            }

            if (result.isSuccess) {
                _isSaved.value = true
            }
            _isLoading.value = false
        }
    }
}
