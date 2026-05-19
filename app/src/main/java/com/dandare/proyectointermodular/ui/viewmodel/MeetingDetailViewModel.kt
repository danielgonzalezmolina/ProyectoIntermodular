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
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado de la pantalla de detalle de una reunión.
 *
 * Observa en tiempo real los cambios del documento Firestore de la reunión.
 * Recarga participantes y juegos solo cuando sus listas cambian para minimizar lecturas.
 * Si el usuario actual es el anfitrión y la hora del evento ya ha pasado, cambia
 * automáticamente el estado a [MeetingStatus.COMMENCED].
 *
 * @param meetingRepository Repositorio de reuniones (Firestore).
 * @param collectionRepository Repositorio de la colección de juegos.
 * @param authRepository Repositorio de autenticación y datos de usuario.
 * @param savedStateHandle Handle de estado guardado con el `meetingId` de navegación.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class MeetingDetailViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val collectionRepository: CollectionRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: String? = savedStateHandle["meetingId"]

    /** Datos actuales de la reunión observados en tiempo real. */
    private val _meeting = MutableStateFlow<Meeting?>(null)
    val meeting = _meeting.asStateFlow()

    /** Lista de juegos de la cola de la reunión. */
    private val _queuedGames = MutableStateFlow<List<CollectionItem>>(emptyList())
    val queuedGames = _queuedGames.asStateFlow()

    /** `true` mientras se procesa la unión o abandono de la reunión. */
    private val _isJoining = MutableStateFlow(false)
    val isJoining = _isJoining.asStateFlow()

    /** Lista de participantes actuales de la reunión. */
    private val _participants = MutableStateFlow<List<User>>(emptyList())
    val participants = _participants.asStateFlow()

    /** UID del usuario actualmente autenticado. */
    val currentUserUid = authRepository.currentUser?.uid
    private var hasAutoCommenced = false
    private var observationJob: Job? = null
    private var lastParticipantUids: List<String>? = null
    private var lastGameIds: List<Long>? = null

    init {
        startObservingMeeting()
    }

    private fun startObservingMeeting() {
        observationJob?.cancel()
        meetingId?.let { id ->
            observationJob = viewModelScope.launch {
                meetingRepository.getMeetingFlow(id)
                    .filterNotNull()
                    .distinctUntilChanged()
                    .collect { foundMeeting ->
                        _meeting.value = foundMeeting
                        
                        // Fetch games if changed
                        if (foundMeeting.gameIds != lastGameIds) {
                            lastGameIds = foundMeeting.gameIds
                            val games = foundMeeting.gameIds.map { gid ->
                                async { collectionRepository.getItemById(gid.toInt()) }
                            }.awaitAll().filterNotNull()
                            _queuedGames.value = games
                        }

                        // Fetch participants if changed
                        if (foundMeeting.participantUids != lastParticipantUids) {
                            lastParticipantUids = foundMeeting.participantUids
                            val users = foundMeeting.participantUids.map { uid ->
                                async { authRepository.getUserData(uid) }
                            }.awaitAll().filterNotNull()
                            
                            // Re-verify UIDs haven't changed during fetch to avoid race conditions
                            if (lastParticipantUids == foundMeeting.participantUids) {
                                _participants.value = users
                            }
                        }

                        // Auto-commence logic
                        if (foundMeeting.hostUid == currentUserUid && !hasAutoCommenced && foundMeeting.status == MeetingStatus.SCHEDULED) {
                            if (System.currentTimeMillis() >= foundMeeting.calculateEventTimestamp()) {
                                hasAutoCommenced = true
                                updateStatus(MeetingStatus.COMMENCED)
                            }
                        }
                    }
            }
        }
    }

    /**
     * Alterna la participación del usuario actual en la reunión.
     * Si ya es participante, abandona; si no lo es, se une.
     * Espera hasta 2 segundos a que el listener en tiempo real refleje el cambio.
     */
    fun toggleAttendance() {
        val uid = currentUserUid ?: return
        val mid = meetingId ?: return
        val wasParticipant = _meeting.value?.participantUids?.contains(uid) == true

        viewModelScope.launch {
            _isJoining.value = true
            try {
                if (wasParticipant) {
                    meetingRepository.leaveMeeting(mid, uid)
                } else {
                    meetingRepository.joinMeeting(mid, uid)
                }
                
                // Wait for the real-time listener to reflect the change before hiding the spinner.
                // This prevents the button from reverting to the old state for a split second.
                var timeout = 0
                while (timeout < 10) { // Max 2 seconds (10 * 200ms)
                    val currentIsParticipant = _meeting.value?.participantUids?.contains(uid) == true
                    if (currentIsParticipant != wasParticipant) break
                    delay(200)
                    timeout++
                }
            } catch (e: Exception) {
                // Log error
            } finally {
                _isJoining.value = false
            }
        }
    }

    /**
     * Actualiza el estado de la reunión en Firestore.
     * @param newStatus Nuevo estado a aplicar.
     */
    fun updateStatus(newStatus: MeetingStatus) {
        val mid = meetingId ?: return
        viewModelScope.launch {
            meetingRepository.updateMeetingStatus(mid, newStatus)
        }
    }

    /** Realiza el borrado lógico de la reunión cambiando su estado a DELETED. */
    fun softDelete() {
        val mid = meetingId ?: return
        viewModelScope.launch {
            meetingRepository.deleteMeetingById(mid)
        }
    }
}
