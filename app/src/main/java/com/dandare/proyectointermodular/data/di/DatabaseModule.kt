package com.dandare.proyectointermodular.data.di

import android.content.Context
import com.dandare.proyectointermodular.data.dao.CollectionDao
import com.dandare.proyectointermodular.data.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt de alcance de aplicación para la base de datos local Room.
 *
 * Proporciona las instancias singleton de [AppDatabase] y [CollectionDao]
 * para ser inyectadas en los repositorios que necesitan acceso a datos locales.
 *
 * @author Daniel González Molina
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Proporciona la instancia singleton de la base de datos Room.
     *
     * @param context Contexto de aplicación necesario para crear la base de datos.
     * @return Instancia de [AppDatabase].
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    /**
     * Proporciona el DAO de la colección a partir de la base de datos.
     *
     * @param db Instancia de [AppDatabase].
     * @return Instancia de [CollectionDao].
     */
    @Provides
    @Singleton
    fun provideCollectionDao(db: AppDatabase): CollectionDao {
        return db.collectionDao()
    }
}