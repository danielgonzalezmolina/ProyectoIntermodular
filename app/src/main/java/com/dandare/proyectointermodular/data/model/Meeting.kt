package com.dandare.proyectointermodular.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meetings")
data class Meeting(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val imageUrl: String,
    val filledSlots: Int = 1,
    val totalSlots: Int,
    val isVirtual: Boolean = false,
    val gameIds: List<Int> = emptyList(), // Store IDs of games from the collection
    val hostId: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)