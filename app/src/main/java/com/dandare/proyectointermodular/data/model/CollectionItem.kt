package com.dandare.proyectointermodular.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de base de datos que representa un elemento de la colección del usuario.
 *
 * Un elemento puede ser un juego de mesa independiente, una expansión, una categoría
 * o un sub-elemento (por ejemplo, una miniatura dentro de un juego base).
 * Se persiste en la tabla `collection_items` mediante Room.
 *
 * @property id Identificador único generado automáticamente.
 * @property name Nombre del elemento.
 * @property imageUrl URL o ruta local de la imagen principal.
 * @property rating Valoración del usuario en escala 0-10.
 * @property minPlayers Número mínimo de jugadores.
 * @property maxPlayers Número máximo de jugadores.
 * @property durationMinutes Duración estimada de una partida en minutos.
 * @property status Estado del elemento: `"Owned"` (poseído) o `"Wishlist"` (deseado).
 * @property description Descripción libre del elemento.
 * @property userTags Etiquetas personalizadas separadas por comas.
 * @property defaultTags Etiquetas predefinidas del enumerado [GameTag].
 * @property galleryImages Lista de rutas locales a imágenes adicionales de la galería.
 * @property acquisitionDate Fecha de adquisición como timestamp Unix en milisegundos.
 * @property purchasePrice Precio de compra en euros.
 * @property currentValue Valor de mercado actual en euros.
 * @property isFavorite Indica si el elemento está marcado como favorito.
 * @property parentId ID del elemento padre si es un sub-elemento; `null` si es de nivel raíz.
 * @property isCategory Si es `true`, el elemento actúa como categoría y puede contener sub-elementos.
 * @property quantity Cantidad de copias en posesión.
 * @property paintedStatus Estado de pintura (usado principalmente en miniaturas).
 *
 * @author Daniel González Molina
 */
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
