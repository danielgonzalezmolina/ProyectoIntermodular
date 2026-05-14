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

enum class SortOption {
    NAME, RATING, DATE
}

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val repository: CollectionRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _statusFilter = MutableStateFlow("All")
    val statusFilter: StateFlow<String> = _statusFilter

    private val _sortOption = MutableStateFlow(SortOption.DATE)
    val sortOption: StateFlow<SortOption> = _sortOption

    private val _tagFilter = MutableStateFlow<Set<String>>(emptySet())
    val tagFilter: StateFlow<Set<String>> = _tagFilter

    val allAvailableTags = repository.getAllUniqueUserTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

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

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onStatusFilterChange(newStatus: String) {
        _statusFilter.value = newStatus
    }

    fun onSortOptionChange(newSort: SortOption) {
        _sortOption.value = newSort
    }

    fun toggleTagFilter(tag: String) {
        val current = _tagFilter.value
        _tagFilter.value = if (tag in current) current - tag else current + tag
    }

    fun clearTagFilters() {
        _tagFilter.value = emptySet()
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch {
            repository.deleteItemById(id)
        }
    }
}
