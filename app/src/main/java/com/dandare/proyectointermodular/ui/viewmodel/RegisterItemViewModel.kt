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

@HiltViewModel
class RegisterItemViewModel @Inject constructor(
    private val repository: CollectionRepository,
    private val imageStorageManager: ImageStorageManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var editingItemId: Int? = savedStateHandle["gameId"]
    private var initialParentId: Int? = savedStateHandle.get<String>("parentId")?.toIntOrNull()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _imageUrl = MutableStateFlow("")
    val imageUrl = _imageUrl.asStateFlow()

    private val _rating = MutableStateFlow("")
    val rating = _rating.asStateFlow()

    private val _minPlayers = MutableStateFlow("")
    val minPlayers = _minPlayers.asStateFlow()

    private val _maxPlayers = MutableStateFlow("")
    val maxPlayers = _maxPlayers.asStateFlow()

    private val _durationMinutes = MutableStateFlow("")
    val durationMinutes = _durationMinutes.asStateFlow()

    private val _status = MutableStateFlow("Owned")
    val status = _status.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _purchasePrice = MutableStateFlow("")
    val purchasePrice = _purchasePrice.asStateFlow()

    private val _currentValue = MutableStateFlow("")
    val currentValue = _currentValue.asStateFlow()

    private val _isCategory = MutableStateFlow(false)
    val isCategory = _isCategory.asStateFlow()

    private val _parentId = MutableStateFlow<Int?>(null)
    val parentId = _parentId.asStateFlow()

    private val _userTags = MutableStateFlow<List<String>>(emptyList())
    val userTags = _userTags.asStateFlow()

    val availableUserTags = repository.getAllUniqueUserTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    private val _defaultTags = MutableStateFlow<List<GameTag>>(emptyList())
    val defaultTags = _defaultTags.asStateFlow()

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

    fun onNameChange(newValue: String) { _name.value = newValue }
    fun onImageUrlChange(newValue: String) { _imageUrl.value = newValue }
    fun onRatingChange(newValue: String) { _rating.value = newValue }
    fun onMinPlayersChange(newValue: String) { _minPlayers.value = newValue }
    fun onMaxPlayersChange(newValue: String) { _maxPlayers.value = newValue }
    fun onDurationMinutesChange(newValue: String) { _durationMinutes.value = newValue }
    fun onStatusChange(newValue: String) { _status.value = newValue }
    fun onDescriptionChange(newValue: String) { _description.value = newValue }
    fun onPurchasePriceChange(newValue: String) { _purchasePrice.value = newValue }
    fun onCurrentValueChange(newValue: String) { _currentValue.value = newValue }
    fun onIsCategoryChange(newValue: Boolean) { _isCategory.value = newValue }
    fun onUserTagsChange(newValue: List<String>) { _userTags.value = newValue }
    fun onDefaultTagsChange(newValue: List<GameTag>) { _defaultTags.value = newValue }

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
