package com.dandare.proyectointermodular.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collection_items")
data class CollectionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val imageUrl: String,
    val rating: Double,
    val minPlayers: Int,
    val maxPlayers: Int,
    val durationMinutes: Int,
    val status: String, // "Owned" or "Wishlist"
    val description: String,
    val userTags: String, // Comma-separated user-defined tags
    val defaultTags: List<GameTag>, // Tags from the enumeration
    val galleryImages: List<String> = emptyList(), // List of local paths to gallery images
    val acquisitionDate: Long,
    val purchasePrice: Double = 0.0,
    val currentValue: Double = 0.0,
    val isFavorite: Boolean = false,
    val parentId: Int? = null, // If not null, this is a sub-item
    val isCategory: Boolean = false, // If true, can contain sub-items
    val quantity: Int = 1,
    val paintedStatus: String? = null // For miniatures/sub-items
)
