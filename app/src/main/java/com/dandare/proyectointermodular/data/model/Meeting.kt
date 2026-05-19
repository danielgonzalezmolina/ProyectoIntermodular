package com.dandare.proyectointermodular.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Enumerado que representa los posibles estados de ciclo de vida de una quedada.
 *
 * @author Daniel González Molina
 */
enum class MeetingStatus {
    /** Quedada planificada y pendiente de celebrarse. */
    SCHEDULED,
    /** Quedada cancelada por el organizador. */
    CANCELLED,
    /** Marcada como eliminada (borrado lógico). */
    DELETED,
    /** La quedada está en curso. */
    COMMENCED,
    /** La quedada ha concluido. */
    FINALIZED
}

/**
 * Modelo de datos que representa una quedada o partida organizada entre usuarios.
 *
 * Se almacena y sincroniza en la colección `meetings` de Firebase Firestore.
 * Los campos de fecha y hora se guardan como cadenas de texto para facilitar
 * la deserialización desde Firestore, y se convierten a timestamp mediante
 * [calculateEventTimestamp].
 *
 * @property id Identificador único del documento en Firestore.
 * @property title Título descriptivo de la quedada.
 * @property description Descripción adicional del evento.
 * @property date Fecha del evento con formato `"MMM dd, yyyy"` (ej. "May 20, 2024").
 * @property time Hora del evento con formato `"HH:mm"` (ej. "18:00").
 * @property location Dirección física o enlace virtual de la quedada.
 * @property imageUrl URL de la imagen representativa del evento.
 * @property isVirtual Indica si la quedada es en línea. Mapeado desde el campo `virtual` de Firestore.
 * @property status Estado actual de la quedada según [MeetingStatus].
 * @property gameIds Lista de IDs de los juegos asociados (tipo Long por compatibilidad con Firestore int64).
 * @property hostUid UID de Firebase del usuario que organiza la quedada.
 * @property invitedFriendsUids Lista de UIDs de amigos invitados.
 * @property participantUids Lista de UIDs de usuarios que han confirmado asistencia.
 * @property totalSlots Número máximo de participantes.
 * @property filledSlots Número actual de participantes confirmados.
 * @property createdAt Timestamp Unix en milisegundos de la fecha de creación.
 *
 * @author Daniel González Molina
 */
data class Meeting(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "", // From Firestore
    val time: String = "", // From Firestore
    val location: String = "",
    val imageUrl: String = "",

    @get:PropertyName("virtual")
    val isVirtual: Boolean = false,

    val status: MeetingStatus = MeetingStatus.SCHEDULED,
    val gameIds: List<Long> = emptyList(), // Firestore uses int64
    val hostUid: String = "",
    val invitedFriendsUids: List<String> = emptyList(),
    val participantUids: List<String> = emptyList(),
    val totalSlots: Int = 4,
    val filledSlots: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Calcula el timestamp Unix en milisegundos combinando los campos [date] y [time].
     *
     * Utilizado para comparar fechas y mostrar cuentas atrás en la interfaz de usuario.
     * Devuelve `0L` si el formato de las cadenas es inválido.
     *
     * @return Timestamp del evento en milisegundos, o `0L` en caso de error.
     */
    @Exclude
    fun calculateEventTimestamp(): Long = try {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        // Assuming your date looks like "May 20, 2024" and time "18:00"
        sdf.parse("$date $time")?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}
