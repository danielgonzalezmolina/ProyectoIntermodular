package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.repository.CollectionRepository
import com.dandare.proyectointermodular.data.util.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel que gestiona el estado de la pantalla de detalle de un juego.
 *
 * Carga el elemento principal a partir del `gameId` del [SavedStateHandle] y expone
 * la lista de subelementos filtrada y ordenada con los mismos criterios que [CollectionViewModel].
 * También gestiona la galería de imágenes adicionales del elemento.
 *
 * @param repository Repositorio de la colección de juegos.
 * @param imageStorageManager Gestor de almacenamiento interno de imágenes.
 * @param savedStateHandle Handle de estado guardado que proporciona el `gameId` de navegación.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GameDetailViewModel @Inject constructor(
    private val repository: CollectionRepository,
    private val imageStorageManager: ImageStorageManager,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    /** Elemento principal cuyo detalle se está visualizando. */
    private val _game = MutableStateFlow<CollectionItem?>(null)
    val game: StateFlow<CollectionItem?> = _game

    /** Texto de búsqueda para filtrar los subelementos. */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    /** Filtro de estado para los subelementos. */
    private val _statusFilter = MutableStateFlow("All")
    val statusFilter: StateFlow<String> = _statusFilter

    /** Criterio de ordenación de los subelementos. */
    private val _sortOption = MutableStateFlow(SortOption.DATE)
    val sortOption: StateFlow<SortOption> = _sortOption

    /** Conjunto de etiquetas activas como filtro sobre los subelementos. */
    private val _tagFilter = MutableStateFlow<Set<String>>(emptySet())
    val tagFilter: StateFlow<Set<String>> = _tagFilter

    /** Etiquetas de usuario disponibles en toda la colección. */
    val allAvailableTags = repository.getAllUniqueUserTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    /** Lista filtrada y ordenada de subelementos del juego principal. */
    val subItems: StateFlow<List<CollectionItem>> = combine(
        _game,
        _searchQuery,
        _statusFilter,
        _sortOption,
        _tagFilter
    ) { game, query, status, sort, selectedTags ->
        Triple(game, query, Triple(status, sort, selectedTags))
    }.flatMapLatest { (game, query, otherFilters) ->
        val (status, sort, selectedTags) = otherFilters
        if (game?.id != null) {
            repository.getSubItems(game.id).map { items ->
                items.filter { item ->
                    val matchesQuery = query.isEmpty() || 
                        item.name.contains(query, ignoreCase = true) ||
                        item.userTags.contains(query, ignoreCase = true) ||
                        item.defaultTags.any { it.displayName.contains(query, ignoreCase = true) }
                    
                    val matchesStatus = status == "All" || item.status == status
                    
                    val itemTags = item.userTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                    val matchesTags = selectedTags.isEmpty() || selectedTags.all { it in itemTags }
                    
                    matchesQuery && matchesStatus && matchesTags
                }.sortedWith(when (sort) {
                    SortOption.NAME -> compareBy { it.name }
                    SortOption.RATING -> compareByDescending { it.rating }
                    SortOption.DATE -> compareByDescending { it.acquisitionDate }
                })
            }
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Observe changes to gameId to reload data
        viewModelScope.launch {
            savedStateHandle.getStateFlow<Int?>("gameId", null).collect { id ->
                loadGame(id)
            }
        }
    }

    private fun loadGame(id: Int?) {
        id?.let {
            viewModelScope.launch {
                val item = repository.getItemById(it)
                _game.value = item
            }
        }
    }

    /** Actualiza el texto de búsqueda para los subelementos. */
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    /** Actualiza el filtro de estado para los subelementos. */
    fun onStatusFilterChange(newStatus: String) {
        _statusFilter.value = newStatus
    }

    /** Cambia el criterio de ordenación de los subelementos. */
    fun onSortOptionChange(newSort: SortOption) {
        _sortOption.value = newSort
    }

    /** Activa o desactiva [tag] en el filtro de etiquetas. */
    fun toggleTagFilter(tag: String) {
        val current = _tagFilter.value
        _tagFilter.value = if (tag in current) current - tag else current + tag
    }

    /** Elimina todos los filtros de etiquetas activos. */
    fun clearTagFilters() {
        _tagFilter.value = emptySet()
    }

    /**
     * Añade imágenes a la galería del juego actual.
     * Cada URI de contenido se copia al almacenamiento interno antes de guardarse.
     * @param uriStrings Lista de URIs de las imágenes a añadir.
     */
    fun addGalleryImages(uriStrings: List<String>) {
        val currentGame = _game.value ?: return
        viewModelScope.launch {
            val internalPaths = uriStrings.mapNotNull { uriString ->
                val internalPath = imageStorageManager.saveImageToInternalStorage(uriString)
                if (internalPath.isNotEmpty()) internalPath else null
            }
            
            if (internalPaths.isNotEmpty()) {
                val updatedImages = currentGame.galleryImages + internalPaths
                val updatedGame = currentGame.copy(galleryImages = updatedImages)
                repository.insertItem(updatedGame)
                _game.value = updatedGame
            }
        }
    }

    /**
     * Elimina el subelemento con el identificador dado.
     * @param id Identificador del subelemento a eliminar.
     */
    fun deleteItem(id: Int) {
        viewModelScope.launch {
            repository.deleteItemById(id)
        }
    }
}
