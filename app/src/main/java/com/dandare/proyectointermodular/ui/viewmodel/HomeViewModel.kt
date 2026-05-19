package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.model.Meeting
import com.dandare.proyectointermodular.data.repository.CollectionRepository
import com.dandare.proyectointermodular.data.repository.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val totalGames: Int = 0,
    val totalMeetings: Int = 0,
    val upcomingMeeting: Meeting? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val meetingRepository: MeetingRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        collectionRepository.getAllItems(),
        meetingRepository.getAllMeetings()
    ) { games, meetings ->
        val now = System.currentTimeMillis()
        val upcoming = meetings
            .filter { it.calculateEventTimestamp() > now }
            .minByOrNull { it.calculateEventTimestamp() }

        HomeUiState(
            totalGames = games.size,
            totalMeetings = meetings.size,
            upcomingMeeting = upcoming,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}
