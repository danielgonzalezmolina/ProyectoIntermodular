package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.Meeting
import com.dandare.proyectointermodular.data.repository.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado de la pantalla de reuniones.
 *
 * Expone la lista reactiva de todas las reuniones obtenida desde Firestore
 * y permite eliminar una reunión por su identificador.
 *
 * @param repository Repositorio de reuniones.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class MeetingsViewModel @Inject constructor(
    private val repository: MeetingRepository
) : ViewModel() {

    /** Lista observable de todas las reuniones. */
    val meetings: StateFlow<List<Meeting>> = repository.getAllMeetings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Elimina (borrado lógico) la reunión con el identificador dado.
     * @param id Identificador de la reunión a eliminar.
     */
    fun deleteMeeting(id: String) {
        viewModelScope.launch {
            repository.deleteMeetingById(id)
        }
    }
}
