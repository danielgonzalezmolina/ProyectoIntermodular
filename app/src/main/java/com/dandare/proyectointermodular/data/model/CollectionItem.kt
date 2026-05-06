package com.dandare.proyectointermodular.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collection_items")
data class CollectionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // e.g., "Stamps", "Coins", "Action Figures"
    val acquisitionDate: Long,
    val isFavorite: Boolean = false
)