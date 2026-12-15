package com.example.dogapp.di

import com.example.dogapp.utils.Constants
import com.example.dogapp.webservice.ApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// (Yair) Modulo de Hilt (Proyecto II): aqui se le explica a Hilt COMO crear las dependencias
// que no puede construir solo (Retrofit, ApiService y Firestore).
// @InstallIn(SingletonComponent) = viven mientras viva la app (una sola instancia).
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // (Yair) Retrofit con la URL base de dog.ceo y Gson para convertir el JSON
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // (Yair) ApiService: Retrofit genera la implementacion de la interfaz
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    // (Yair) Firestore (Proyecto II): reemplaza a Room. Hilt entrega la misma instancia
    // al Repository. Esta base de datos vive en la nube de Firebase.
    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    // (Joel) HU1 + Hilt (Proyecto II): Firebase Authentication para el AuthRepository
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }
}
