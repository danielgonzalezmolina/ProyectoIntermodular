package com.dandare.proyectointermodular.ui.viewmodel

import android.util.Log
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel que gestiona el formulario multistep de creación y edición de reuniones.
 *
 * Cuando el [SavedStateHandle] contiene un `meetingId` válido, el formulario se
 * precarga con los datos de la reunión existente (modo edición). Sin él crea una
 * reunión nueva. La imagen de portada se extrae automáticamente del primer juego
 * seleccionado.
 *
 * @param meetingRepository Repositorio de reuniones (Firestore).
 * @param collectionRepository Repositorio de la colección de juegos.
 * @param authRepository Repositorio de autenticación y datos de usuario.
 * @param savedStateHandle Handle de estado guardado con `meetingId` opcional.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class HostMeetingViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val collectionRepository: CollectionRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: String? = savedStateHandle.get<String>("meetingId")?.takeIf {
        it.isNotBlank() && it != "{meetingId}"
    }

    /** Paso actual del formulario multistep (0–3). */
    private val _currentStep = MutableStateFlow(0)
    val currentStep = _currentStep.asStateFlow()

    /** Título de la reunión. */
    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    /** Descripción de la reunión. */
    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    /** Marca de tiempo Unix (ms) del evento. */
    private val _eventTimestamp = MutableStateFlow(System.currentTimeMillis())
    val eventTimestamp = _eventTimestamp.asStateFlow()

    /** Lugar de celebración de la reunión. */
    private val _location = MutableStateFlow("")
    val location = _location.asStateFlow()

    /** Identificadores de los juegos seleccionados para la reunión. */
    private val _selectedGameIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedGameIds = _selectedGameIds.asStateFlow()

    /** UIDs de los amigos invitados. */
    private val _selectedFriendUids = MutableStateFlow<Set<String>>(emptySet())
    val selectedFriendUids = _selectedFriendUids.asStateFlow()

    /** Número total de plazas disponibles. */
    private val _totalSlots = MutableStateFlow(4)
    val totalSlots = _totalSlots.asStateFlow()

    /** Lista de amigos del usuario actual disponibles para invitar. */
    private val _friends = MutableStateFlow<List<User>>(emptyList())
    val friends = _friends.asStateFlow()

    /** `true` cuando la reunión ha sido guardada con éxito. */
    private val _isSaved = MutableStateFlow(false)
    val isSaved = _isSaved.asStateFlow()

    /** `true` mientras se realiza una operación asíncrona. */
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    /** Lista de juegos disponibles para seleccionar en la reunión. */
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
                    _eventTimestamp.value = it.calculateEventTimestamp()
                    _location.value = it.location
                    _selectedGameIds.value = it.gameIds.map { it.toInt() }.toSet()
                    _selectedFriendUids.value = it.invitedFriendsUids.toSet()
                    _totalSlots.value = it.totalSlots
                }
                _isLoading.value = false
            }
        }
    }

    /** Actualiza el título de la reunión. */
    fun onTitleChange(value: String) { _title.value = value }
    /** Actualiza la descripción de la reunión. */
    fun onDescriptionChange(value: String) { _description.value = value }
    /** Actualiza el lugar de la reunión. */
    fun onLocationChange(value: String) { _location.value = value }
    /** Actualiza el número total de plazas. */
    fun onTotalSlotsChange(value: Int) { _totalSlots.value = value }

    /**
     * Actualiza la marca de tiempo del evento.
     * @param value Nuevo valor en milisegundos Unix.
     */
    fun onEventTimestampChange(value: Long) {
        _eventTimestamp.value = value
    }

    /** Avanza al siguiente paso del formulario (máximo paso 3). */
    fun nextStep() {
        if (_currentStep.value < 3) {
            _currentStep.value += 1
        }
    }

    /** Retrocede al paso anterior del formulario (mínimo paso 0). */
    fun previousStep() {
        if (_currentStep.value > 0) {
            _currentStep.value -= 1
        }
    }

    /** Activa o desactiva la selección del juego con el identificador [gameId]. */
    fun toggleGameSelection(gameId: Int) {
        val current = _selectedGameIds.value
        _selectedGameIds.value = if (gameId in current) current - gameId else current + gameId
    }

    /** Activa o desactiva la invitación al amigo con el UID [uid]. */
    fun toggleFriendSelection(uid: String) {
        val current = _selectedFriendUids.value
        _selectedFriendUids.value = if (uid in current) current - uid else current + uid
    }

    /**
     * Guarda la reunión en Firestore (crea o actualiza según [meetingId]).
     * La imagen de portada se extrae automáticamente del primer juego seleccionado.
     * No hace nada si [title] está vacío o no hay usuario autenticado.
     */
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

            val result = if (meetingId == null) {
                // Creating a new meeting
                val newMeeting = Meeting(
                    title = _title.value,
                    description = _description.value,
                    date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(_eventTimestamp.value)),
                    time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(_eventTimestamp.value)),
                    location = _location.value,
                    imageUrl = meetingImageUrl,
                    status = MeetingStatus.SCHEDULED,
                    gameIds = _selectedGameIds.value.map { it.toLong() }.toList(),
                    hostUid = hostUid,
                    invitedFriendsUids = _selectedFriendUids.value.toList(),
                    participantUids = listOf(hostUid), // Host is the first participant
                    totalSlots = _totalSlots.value,
                    filledSlots = 1,
                    createdAt = System.currentTimeMillis()
                )
                meetingRepository.createMeeting(newMeeting)
            } else {
                // Updating an existing meeting
                val existing = meetingRepository.getMeetingById(meetingId)
                if (existing != null) {
                    val updatedMeeting = existing.copy(
                        title = _title.value,
                        description = _description.value,
                        date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(_eventTimestamp.value)),
                        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(_eventTimestamp.value)),
                        location = _location.value,
                        imageUrl = meetingImageUrl,
                        gameIds = _selectedGameIds.value.map { it.toLong() }.toList(),
                        invitedFriendsUids = _selectedFriendUids.value.toList(),
                        totalSlots = _totalSlots.value,
                        // Update status if time passed, otherwise preserve
                        status = if (System.currentTimeMillis() >= _eventTimestamp.value) MeetingStatus.COMMENCED else existing.status
                    )
                    val updateRes = meetingRepository.updateMeeting(updatedMeeting)
                    if (updateRes.isSuccess) Result.success(meetingId)
                    else Result.failure(updateRes.exceptionOrNull() ?: Exception("Update failed"))
                } else {
                    Result.failure(Exception("Could not find meeting to update. It may have been deleted or you lack permissions."))
                }
            }

            if (result.isSuccess) {
                _isSaved.value = true
            } else {
                Log.e("HostMeetingViewModel", "Failed to save meeting: ${result.exceptionOrNull()?.message}", result.exceptionOrNull())
            }
            _isLoading.value = false
        }
    }
}
