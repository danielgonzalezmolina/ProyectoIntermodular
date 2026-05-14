package com.dandare.proyectointermodular.data.database

import androidx.room.TypeConverter
import com.dandare.proyectointermodular.data.model.GameTag

class Converters {
    @TypeConverter
    fun fromGameTagList(value: List<GameTag>): String {
        return value.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toGameTagList(value: String): List<GameTag> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").map { GameTag.valueOf(it) }
    }

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString("|")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("|")
    }

    @TypeConverter
    fun fromIntList(value: List<Int>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toIntList(value: String): List<Int> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").mapNotNull { it.toIntOrNull() }
    }
}
