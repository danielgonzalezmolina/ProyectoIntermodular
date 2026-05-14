package com.dandare.proyectointermodular.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dandare.proyectointermodular.data.model.CollectionItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collection_items WHERE parentId IS NULL ORDER BY name ASC")
    fun getTopLevelItems(): Flow<List<CollectionItem>>

    @Query("SELECT * FROM collection_items WHERE parentId = :parentId ORDER BY name ASC")
    fun getSubItems(parentId: Int): Flow<List<CollectionItem>>

    @Query("SELECT * FROM collection_items ORDER BY name ASC")
    fun getAllItems(): Flow<List<CollectionItem>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertItem(item: CollectionItem)

    @Delete
    suspend fun deleteItem(item: CollectionItem)

    @Query("DELETE FROM collection_items WHERE id = :id")
    suspend fun deleteItemById(id: Int)

    @Query("SELECT * FROM collection_items WHERE id = :id")
    suspend fun getItemById(id: Int): CollectionItem?

    @Query("SELECT userTags FROM collection_items")
    fun getAllUserTags(): Flow<List<String>>
}