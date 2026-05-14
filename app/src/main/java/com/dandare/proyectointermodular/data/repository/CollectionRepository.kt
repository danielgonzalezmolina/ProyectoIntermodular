package com.dandare.proyectointermodular.data.repository

import com.dandare.proyectointermodular.data.dao.CollectionDao
import com.dandare.proyectointermodular.data.model.CollectionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepository @Inject constructor(
    private val collectionDao: CollectionDao
) {
    fun getAllItems(): Flow<List<CollectionItem>> = collectionDao.getAllItems()

    fun getTopLevelItems(): Flow<List<CollectionItem>> = collectionDao.getTopLevelItems()

    fun getSubItems(parentId: Int): Flow<List<CollectionItem>> = collectionDao.getSubItems(parentId)

    suspend fun insertItem(item: CollectionItem) = collectionDao.insertItem(item)

    suspend fun deleteItem(item: CollectionItem) = collectionDao.deleteItem(item)

    suspend fun deleteItemById(id: Int) = collectionDao.deleteItemById(id)

    suspend fun getItemById(id: Int) = collectionDao.getItemById(id)

    fun getAllUniqueUserTags(): Flow<Set<String>> = collectionDao.getAllUserTags().map { tagsList ->
        tagsList.flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}
