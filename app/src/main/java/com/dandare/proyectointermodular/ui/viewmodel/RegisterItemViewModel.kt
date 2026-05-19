package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.model.GameTag
import com.dandare.proyectointermodular.data.repository.CollectionRepository
import com.dandare.proyectointermodular.data.util.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado del formulario de registro y edición de elementos.
 *
 * Cuando el [SavedStateHandle] contiene un `gameId`, el formulario se inicializa con
 * los datos del elemento existente (modo edición). Sin él, crea uno nuevo opcionalmente
 * asociado a un `parentId`.
 *
 * @param repository Repositorio de la colección de juegos.
 * @param imageStorageManager Gestor de almacenamiento interno de imágenes.
 * @param savedStateHandle Handle de estado guardado con `gameId` o `parentId` opcionales.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class RegisterItemViewModel @Inject constructor(
    private val repository: CollectionRepository,
    private val imageStorageManager: ImageStorageManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var editingItemId: Int? = savedStateHandle["gameId"]
    private var initialParentId: Int? = savedStateHandle.get<String>("parentId")?.toIntOrNull()

    /** Nombre del elemento. */
    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    /** URL o ruta local de la imagen de portada. */
    private val _imageUrl = MutableStateFlow("")
    val imageUrl = _imageUrl.asStateFlow()

    /** Valoración del elemento (0.0–10.0). */
    private val _rating = MutableStateFlow("")
    val rating = _rating.asStateFlow()

    /** Número mínimo de jugadores. */
    private val _minPlayers = MutableStateFlow("")
    val minPlayers = _minPlayers.asStateFlow()

    /** Número máximo de jugadores. */
    private val _maxPlayers = MutableStateFlow("")
    val maxPlayers = _maxPlayers.asStateFlow()

    /** Duración media de la partida en minutos. */
    private val _durationMinutes = MutableStateFlow("")
    val durationMinutes = _durationMinutes.asStateFlow()

    /** Estado del elemento ("Owned" o "Wishlist"). */
    private val _status = MutableStateFlow("Owned")
    val status = _status.asStateFlow()

    /** Descripción o notas del elemento. */
    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    /** Precio de compra del elemento. */
    private val _purchasePrice = MutableStateFlow("")
    val purchasePrice = _purchasePrice.asStateFlow()

    /** Valor de mercado actual estimado. */
    private val _currentValue = MutableStateFlow("")
    val currentValue = _currentValue.asStateFlow()

    /** `true` si el elemento es una categoría (nodo padre sin datos de juego). */
    private val _isCategory = MutableStateFlow(false)
    val isCategory = _isCategory.asStateFlow()

    /** Identificador del elemento padre, o `null` si es de nivel superior. */
    private val _parentId = MutableStateFlow<Int?>(null)
    val parentId = _parentId.asStateFlow()

    /** Etiquetas personalizadas del usuario. */
    private val _userTags = MutableStateFlow<List<String>>(emptyList())
    val userTags = _userTags.asStateFlow()

    /** Conjunto de etiquetas de usuario ya existentes en la colección. */
    val availableUserTags = repository.getAllUniqueUserTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    /** Etiquetas predefinidas del sistema seleccionadas. */
    private val _defaultTags = MutableStateFlow<List<GameTag>>(emptyList())
    val defaultTags = _defaultTags.asStateFlow()

    /** `true` cuando el elemento ha sido guardado correctamente. */
    private val _isSaved = MutableStateFlow(false)
    val isSaved = _isSaved.asStateFlow()

    init {
        editingItemId?.let { id ->
            viewModelScope.launch {
                repository.getItemById(id)?.let { item ->
                    _name.value = item.name
                    _imageUrl.value = item.imageUrl
                    _rating.value = item.rating.toString()
                    _minPlayers.value = item.minPlayers.toString()
                    _maxPlayers.value = item.maxPlayers.toString()
                    _durationMinutes.value = item.durationMinutes.toString()
                    _status.value = item.status
                    _description.value = item.description
                    _purchasePrice.value = item.purchasePrice.toString()
                    _currentValue.value = item.currentValue.toString()
                    _isCategory.value = item.isCategory
                    _parentId.value = item.parentId
                    _userTags.value = item.userTags.split(",").filter { it.isNotEmpty() }
                    _defaultTags.value = item.defaultTags
                }
            }
        } ?: run {
            _parentId.value = initialParentId
        }
    }

    /** Actualiza el nombre del elemento. */
    fun onNameChange(newValue: String) { _name.value = newValue }
    /** Actualiza la URL o ruta de imagen del elemento. */
    fun onImageUrlChange(newValue: String) { _imageUrl.value = newValue }
    /** Actualiza la valoración del elemento. */
    fun onRatingChange(newValue: String) { _rating.value = newValue }
    /** Actualiza el número mínimo de jugadores. */
    fun onMinPlayersChange(newValue: String) { _minPlayers.value = newValue }
    /** Actualiza el número máximo de jugadores. */
    fun onMaxPlayersChange(newValue: String) { _maxPlayers.value = newValue }
    /** Actualiza la duración media en minutos. */
    fun onDurationMinutesChange(newValue: String) { _durationMinutes.value = newValue }
    /** Actualiza el estado del elemento ("Owned" / "Wishlist"). */
    fun onStatusChange(newValue: String) { _status.value = newValue }
    /** Actualiza la descripción del elemento. */
    fun onDescriptionChange(newValue: String) { _description.value = newValue }
    /** Actualiza el precio de compra. */
    fun onPurchasePriceChange(newValue: String) { _purchasePrice.value = newValue }
    /** Actualiza el valor de mercado actual. */
    fun onCurrentValueChange(newValue: String) { _currentValue.value = newValue }
    /** Cambia si el elemento es una categoría. */
    fun onIsCategoryChange(newValue: Boolean) { _isCategory.value = newValue }
    /** Actualiza la lista de etiquetas personalizadas del usuario. */
    fun onUserTagsChange(newValue: List<String>) { _userTags.value = newValue }
    /** Actualiza la lista de etiquetas predefinidas seleccionadas. */
    fun onDefaultTagsChange(newValue: List<GameTag>) { _defaultTags.value = newValue }

    /**
     * Persiste el elemento en la base de datos local.
     * Si la imagen no es una URL remota, la copia al almacenamiento interno antes de guardar.
     * No hace nada si [name] está vacío.
     */
    fun saveItem() {
        if (_name.value.isBlank()) return
        
        viewModelScope.launch {
            val internalImageUrl = if (_imageUrl.value.startsWith("http") || _imageUrl.value.isEmpty()) {
                _imageUrl.value 
            } else {
                imageStorageManager.saveImageToInternalStorage(_imageUrl.value)
            }

            val item = CollectionItem(
                id = editingItemId ?: 0,
                name = _name.value,
                imageUrl = internalImageUrl,
                rating = _rating.value.toDoubleOrNull() ?: 0.0,
                minPlayers = _minPlayers.value.toIntOrNull() ?: 1,
                maxPlayers = _maxPlayers.value.toIntOrNull() ?: _minPlayers.value.toIntOrNull() ?: 1,
                durationMinutes = _durationMinutes.value.toIntOrNull() ?: 0,
                status = _status.value,
                description = _description.value,
                purchasePrice = _purchasePrice.value.toDoubleOrNull() ?: 0.0,
                currentValue = _currentValue.value.toDoubleOrNull() ?: 0.0,
                isCategory = _isCategory.value,
                parentId = _parentId.value,
                quantity = 1,
                paintedStatus = null,
                userTags = _userTags.value.joinToString(","),
                defaultTags = _defaultTags.value,
                acquisitionDate = System.currentTimeMillis()
            )
            repository.insertItem(item)
            _isSaved.value = true
        }
    }
}
