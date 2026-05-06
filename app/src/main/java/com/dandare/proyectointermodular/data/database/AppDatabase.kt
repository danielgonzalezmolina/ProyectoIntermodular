package com.dandare.proyectointermodular.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dandare.proyectointermodular.data.dao.CollectionDao
import com.dandare.proyectointermodular.data.model.CollectionItem

@Database(entities = [CollectionItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun collectionDao(): CollectionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hobbies_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}