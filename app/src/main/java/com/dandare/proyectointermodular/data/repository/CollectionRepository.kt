package com.dandare.proyectointermodular.data.repository

import com.dandare.proyectointermodular.data.dao.CollectionDao
import com.dandare.proyectointermodular.data.model.CollectionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio que gestiona el acceso a los datos de la colección del usuario.
 *
 * Actúa como capa de abstracción entre los ViewModels y [CollectionDao],
 * delegando todas las operaciones en el DAO de Room para persistencia local.
 *
 * @param collectionDao DAO de acceso a los elementos de la colección.
 *
 * @author Daniel González Molina
 */
@Singleton
class CollectionRepository @Inject constructor(
    private val collectionDao: CollectionDao
) {
    /**
     * Obtiene todos los elementos de la colección sin filtrar.
     *
     * @return Flujo reactivo con la lista completa de [CollectionItem].
     */
    fun getAllItems(): Flow<List<CollectionItem>> = collectionDao.getAllItems()

    /**
     * Obtiene solo los elementos raíz (sin padre) de la colección.
     *
     * @return Flujo reactivo con los elementos de nivel superior.
     */
    fun getTopLevelItems(): Flow<List<CollectionItem>> = collectionDao.getTopLevelItems()

    /**
     * Obtiene los sub-elementos hijos de un elemento categórico.
     *
     * @param parentId ID del elemento padre.
     * @return Flujo reactivo con la lista de sub-elementos.
     */
    fun getSubItems(parentId: Int): Flow<List<CollectionItem>> = collectionDao.getSubItems(parentId)

    /**
     * Inserta o actualiza un elemento en la base de datos local.
     *
     * @param item Elemento a persistir.
     */
    suspend fun insertItem(item: CollectionItem) = collectionDao.insertItem(item)

    /**
     * Elimina un elemento de la base de datos local.
     *
     * @param item Elemento a eliminar.
     */
    suspend fun deleteItem(item: CollectionItem) = collectionDao.deleteItem(item)

    /**
     * Elimina un elemento por su identificador único.
     *
     * @param id ID del elemento a eliminar.
     */
    suspend fun deleteItemById(id: Int) = collectionDao.deleteItemById(id)

    /**
     * Recupera un elemento concreto por su ID.
     *
     * @param id ID del elemento buscado.
     * @return El [CollectionItem] correspondiente o `null` si no existe.
     */
    suspend fun getItemById(id: Int) = collectionDao.getItemById(id)

    /**
     * Obtiene el conjunto de etiquetas de usuario únicas de toda la colección.
     *
     * Procesa las cadenas separadas por comas de cada elemento y las devuelve
     * como un conjunto sin duplicados, útil para los filtros de búsqueda.
     *
     * @return Flujo reactivo con el conjunto de etiquetas únicas.
     */
    fun getAllUniqueUserTags(): Flow<Set<String>> = collectionDao.getAllUserTags().map { tagsList ->
        tagsList.flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}
