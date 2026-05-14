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

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideCollectionDao(db: AppDatabase): CollectionDao {
        return db.collectionDao()
    }

    @Provides
    @Singleton
    fun provideMeetingDao(db: AppDatabase): com.dandare.proyectointermodular.data.dao.MeetingDao {
        return db.meetingDao()
    }
}