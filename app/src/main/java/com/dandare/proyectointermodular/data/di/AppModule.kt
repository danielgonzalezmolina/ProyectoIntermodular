package com.dandare.proyectointermodular.data.di

import android.content.Context
import android.content.res.Resources
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt de alcance de aplicación para dependencias generales.
 *
 * Proporciona instancias singleton de los servicios Firebase (Auth, Firestore, Storage)
 * y del contexto de aplicación para ser inyectados en repositorios y otras clases.
 *
 * @author Daniel González Molina
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Proporciona los recursos de la aplicación.
     *
     * @param context Contexto de aplicación.
     * @return Instancia de [Resources].
     */
    @Provides
    @Singleton
    fun provideResources(@ApplicationContext context: Context): Resources {
        return context.resources
    }

    /**
     * Proporciona el contexto de aplicación para inyección en clases que no son Activities.
     *
     * @param context Contexto de aplicación.
     * @return Instancia de [Context].
     */
    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    /**
     * Proporciona la instancia singleton de Firebase Authentication.
     *
     * @return Instancia de [FirebaseAuth].
     */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Proporciona la instancia singleton de Firebase Firestore.
     *
     * @return Instancia de [FirebaseFirestore].
     */
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Proporciona la instancia singleton de Firebase Storage.
     *
     * @return Instancia de [FirebaseStorage].
     */
    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}