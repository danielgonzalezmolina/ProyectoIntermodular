package com.dandare.proyectointermodular.data.database

import androidx.room.TypeConverter
import com.dandare.proyectointermodular.data.model.GameTag

/**
 * Convertidores de tipo para Room.
 *
 * Permite a Room serializar y deserializar tipos complejos (listas y enumerados)
 * que no tienen soporte nativo en SQLite, almacenándolos como cadenas de texto.
 *
 * @author Daniel González Molina
 */
class Converters {

    /**
     * Convierte una lista de [GameTag] a una cadena de texto con los nombres separados por comas.
     *
     * @param value Lista de etiquetas a serializar.
     * @return Cadena con los nombres de las etiquetas.
     */
    @TypeConverter
    fun fromGameTagList(value: List<GameTag>): String {
        return value.joinToString(",") { it.name }
    }

    /**
     * Convierte una cadena de nombres separados por comas a una lista de [GameTag].
     *
     * @param value Cadena serializada.
     * @return Lista de etiquetas deserializada.
     */
    @TypeConverter
    fun toGameTagList(value: String): List<GameTag> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").map { GameTag.valueOf(it) }
    }

    /**
     * Convierte una lista de cadenas a una sola cadena con separador `|`.
     *
     * @param value Lista de cadenas a serializar.
     * @return Cadena unida con `|`.
     */
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString("|")
    }

    /**
     * Convierte una cadena con separador `|` a una lista de cadenas.
     *
     * @param value Cadena serializada.
     * @return Lista de cadenas deserializada.
     */
    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("|")
    }

    /**
     * Convierte una lista de enteros a una cadena de números separados por comas.
     *
     * @param value Lista de enteros a serializar.
     * @return Cadena con los números.
     */
    @TypeConverter
    fun fromIntList(value: List<Int>): String {
        return value.joinToString(",")
    }

    /**
     * Convierte una cadena de números separados por comas a una lista de enteros.
     *
     * @param value Cadena serializada.
     * @return Lista de enteros deserializada.
     */
    @TypeConverter
    fun toIntList(value: String): List<Int> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").mapNotNull { it.toIntOrNull() }
    }
}
