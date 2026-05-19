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

/**
 * Estado de la interfaz de usuario de la pantalla de inicio.
 *
 * @property totalGames Número total de juegos en la colección.
 * @property totalMeetings Número total de reuniones registradas.
 * @property upcomingMeeting Próxima reunión futura, o `null` si no hay ninguna.
 * @property isLoading `true` mientras los datos se están cargando.
 *
 * @author Daniel González Molina
 */
data class HomeUiState(
    val totalGames: Int = 0,
    val totalMeetings: Int = 0,
    val upcomingMeeting: Meeting? = null,
    val isLoading: Boolean = true
)

/**
 * ViewModel que gestiona el estado del panel de inicio (dashboard).
 *
 * Combina datos de la colección y de reuniones para ofrecer un resumen:
 * total de juegos, total de reuniones y la próxima reunión futura.
 *
 * @param collectionRepository Repositorio de la colección de juegos.
 * @param meetingRepository Repositorio de reuniones.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val meetingRepository: MeetingRepository
) : ViewModel() {

    /** Estado observable de la pantalla de inicio. */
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
