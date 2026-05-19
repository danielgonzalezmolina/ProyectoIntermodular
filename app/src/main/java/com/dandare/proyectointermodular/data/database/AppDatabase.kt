package com.dandare.proyectointermodular.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dandare.proyectointermodular.data.dao.CollectionDao
import com.dandare.proyectointermodular.data.model.CollectionItem

/**
 * Base de datos Room local de la aplicación.
 *
 * Gestiona el almacenamiento persistente de los elementos de la colección del usuario
 * mediante SQLite. Utiliza el patrón Singleton para garantizar una única instancia.
 * En caso de cambio de esquema se aplica migración destructiva (los datos locales se pierden).
 *
 * @author Daniel González Molina
 */
@Database(entities = [CollectionItem::class], version = 8, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Proporciona el DAO de acceso a los elementos de la colección.
     *
     * @return Instancia de [CollectionDao].
     */
    abstract fun collectionDao(): CollectionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Devuelve la instancia singleton de la base de datos, creándola si no existe.
         *
         * @param context Contexto de aplicación necesario para construir la base de datos.
         * @return Instancia de [AppDatabase].
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hobbies_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
