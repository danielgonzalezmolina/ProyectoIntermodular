package com.dandare.proyectointermodular.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dandare.proyectointermodular.data.model.CollectionItem
import kotlinx.coroutines.flow.Flow

/**
 * Objeto de acceso a datos (DAO) para la entidad [CollectionItem] en Room.
 *
 * Define las operaciones CRUD sobre la tabla `collection_items` de la base de datos local.
 * Todas las consultas de lectura devuelven [Flow] para observar cambios en tiempo real.
 *
 * @author Daniel González Molina
 */
@Dao
interface CollectionDao {

    /**
     * Obtiene todos los elementos raíz de la colección (sin elemento padre), ordenados por nombre.
     *
     * @return Flujo reactivo con la lista de elementos de nivel superior.
     */
    @Query("SELECT * FROM collection_items WHERE parentId IS NULL ORDER BY name ASC")
    fun getTopLevelItems(): Flow<List<CollectionItem>>

    /**
     * Obtiene los sub-elementos que pertenecen a un elemento padre concreto, ordenados por nombre.
     *
     * @param parentId ID del elemento padre cuyos hijos se quieren recuperar.
     * @return Flujo reactivo con la lista de sub-elementos.
     */
    @Query("SELECT * FROM collection_items WHERE parentId = :parentId ORDER BY name ASC")
    fun getSubItems(parentId: Int): Flow<List<CollectionItem>>

    /**
     * Obtiene todos los elementos de la colección sin filtrar, ordenados por nombre.
     *
     * @return Flujo reactivo con la lista completa de elementos.
     */
    @Query("SELECT * FROM collection_items ORDER BY name ASC")
    fun getAllItems(): Flow<List<CollectionItem>>

    /**
     * Inserta o reemplaza un elemento en la base de datos.
     *
     * @param item Elemento a insertar o actualizar.
     */
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertItem(item: CollectionItem)

    /**
     * Elimina un elemento de la base de datos.
     *
     * @param item Elemento a eliminar.
     */
    @Delete
    suspend fun deleteItem(item: CollectionItem)

    /**
     * Elimina un elemento por su identificador único.
     *
     * @param id ID del elemento a eliminar.
     */
    @Query("DELETE FROM collection_items WHERE id = :id")
    suspend fun deleteItemById(id: Int)

    /**
     * Recupera un único elemento por su ID.
     *
     * @param id ID del elemento buscado.
     * @return El elemento encontrado o `null` si no existe.
     */
    @Query("SELECT * FROM collection_items WHERE id = :id")
    suspend fun getItemById(id: Int): CollectionItem?

    /**
     * Obtiene la columna de etiquetas de usuario de todos los elementos.
     * Utilizado para construir el listado de etiquetas únicas disponibles en los filtros.
     *
     * @return Flujo reactivo con la lista de cadenas de etiquetas (separadas por comas).
     */
    @Query("SELECT userTags FROM collection_items")
    fun getAllUserTags(): Flow<List<String>>
}