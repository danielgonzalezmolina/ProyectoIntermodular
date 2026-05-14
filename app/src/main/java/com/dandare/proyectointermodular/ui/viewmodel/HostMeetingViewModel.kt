package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.model.Meeting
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
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _date = MutableStateFlow("Oct 24, 2023")
    val date = _date.asStateFlow()

    private val _time = MutableStateFlow("19:00")
    val time = _time.asStateFlow()

    private val _location = MutableStateFlow("The Gaming Attic, 42 Pixel Lane")
    val location = _location.asStateFlow()

    private val _selectedGameIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedGameIds = _selectedGameIds.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved = _isSaved.asStateFlow()

    val availableGames: StateFlow<List<CollectionItem>> = collectionRepository.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onTitleChange(value: String) { _title.value = value }
    fun onDescriptionChange(value: String) { _description.value = value }
    fun onDateChange(value: String) { _date.value = value }
    fun onTimeChange(value: String) { _time.value = value }
    fun onLocationChange(value: String) { _location.value = value }

    fun toggleGameSelection(gameId: Int) {
        val current = _selectedGameIds.value
        _selectedGameIds.value = if (gameId in current) current - gameId else current + gameId
    }

    fun finalizeSetup() {
        if (_title.value.isBlank()) return

        viewModelScope.launch {
            val meeting = Meeting(
                title = _title.value,
                description = _description.value,
                date = _date.value,
                time = _time.value,
                location = _location.value,
                imageUrl = "https://images.unsplash.com/photo-1611891487122-207579d67d98?q=80&w=2070&auto=format&fit=crop",
                totalSlots = 5,
                gameIds = _selectedGameIds.value.toList()
            )
            meetingRepository.insertMeeting(meeting)
            _isSaved.value = true
        }
    }
}
