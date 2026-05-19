package com.dandare.proyectointermodular.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Criterio de ordenación disponible para la lista de la colección.
 *
 * @author Daniel González Molina
 */
enum class SortOption {
    /** Ordena alfabéticamente por nombre. */
    NAME,
    /** Ordena de mayor a menor valoración. */
    RATING,
    /** Ordena por fecha de adquisición más reciente. */
    DATE
}

/**
 * ViewModel que gestiona el estado de la pantalla de colección.
 *
 * Combina los flujos de la colección con los filtros activos (búsqueda de texto,
 * estado, etiquetas y criterio de ordenación) para exponer una lista reactiva y filtrada.
 *
 * @param repository Repositorio de la colección de juegos.
 *
 * @author Daniel González Molina
 */
@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val repository: CollectionRepository
) : ViewModel() {

    /** Texto de búsqueda introducido por el usuario. */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    /** Filtro de estado seleccionado ("All", "Owned", "Wishlist"). */
    private val _statusFilter = MutableStateFlow("All")
    val statusFilter: StateFlow<String> = _statusFilter

    /** Criterio de ordenación activo. */
    private val _sortOption = MutableStateFlow(SortOption.DATE)
    val sortOption: StateFlow<SortOption> = _sortOption

    /** Conjunto de etiquetas de usuario activas como filtro. */
    private val _tagFilter = MutableStateFlow<Set<String>>(emptySet())
    val tagFilter: StateFlow<Set<String>> = _tagFilter

    /** Conjunto de todas las etiquetas de usuario disponibles en la colección. */
    val allAvailableTags = repository.getAllUniqueUserTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    /** Lista filtrada y ordenada de elementos de la colección de nivel superior. */
    val collectionItems: StateFlow<List<CollectionItem>> = combine(
        repository.getAllItems(),
        _searchQuery,
        _statusFilter,
        _sortOption,
        _tagFilter
    ) { items, query, status, sort, selectedTags ->
        items.filter { item ->
            val matchesQuery = query.isEmpty() || 
                item.name.contains(query, ignoreCase = true) ||
                item.userTags.contains(query, ignoreCase = true) ||
                item.defaultTags.any { it.displayName.contains(query, ignoreCase = true) }
            
            val matchesStatus = status == "All" || item.status == status
            
            val itemTags = item.userTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            val matchesTags = selectedTags.isEmpty() || selectedTags.all { it in itemTags }

            val matchesHierarchy = item.parentId == null
            
            matchesQuery && matchesStatus && matchesHierarchy && matchesTags
        }.sortedWith(when (sort) {
            SortOption.NAME -> compareBy { it.name }
            SortOption.RATING -> compareByDescending { it.rating }
            SortOption.DATE -> compareByDescending { it.acquisitionDate }
        })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /** Actualiza el texto de búsqueda. */
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    /** Actualiza el filtro de estado ("All", "Owned", "Wishlist"). */
    fun onStatusFilterChange(newStatus: String) {
        _statusFilter.value = newStatus
    }

    /** Cambia el criterio de ordenación activo. */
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
     * Elimina el elemento con el identificador dado de la colección.
     * @param id Identificador del elemento a eliminar.
     */
    fun deleteItem(id: Int) {
        viewModelScope.launch {
            repository.deleteItemById(id)
        }
    }
}
