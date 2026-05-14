package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MeetingDetailViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val collectionRepository: CollectionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: Int? = savedStateHandle["meetingId"]

    private val _meeting = MutableStateFlow<Meeting?>(null)
    val meeting = _meeting.asStateFlow()

    private val _queuedGames = MutableStateFlow<List<CollectionItem>>(emptyList())
    val queuedGames = _queuedGames.asStateFlow()

    init {
        loadMeeting()
    }

    private fun loadMeeting() {
        meetingId?.let { id ->
            viewModelScope.launch {
                val foundMeeting = meetingRepository.getMeetingById(id)
                _meeting.value = foundMeeting
                
                foundMeeting?.gameIds?.let { ids ->
                    val games = ids.mapNotNull { collectionRepository.getItemById(it) }
                    _queuedGames.value = games
                }
            }
        }
    }
}
