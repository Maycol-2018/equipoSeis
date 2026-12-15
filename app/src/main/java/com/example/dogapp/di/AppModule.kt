package com.example.dogapp.di

import android.content.Context
import com.example.dogapp.data.AppDatabase
import com.example.dogapp.data.AppointmentDao
import com.example.dogapp.utils.Constants
import com.example.dogapp.webservice.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// (Yair) Modulo de Hilt (Proyecto II): aqui se le explica a Hilt COMO crear las dependencias
// que no puede construir solo (Retrofit, ApiService, base de datos y DAO).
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

    // (Yair) Base de datos Room. Se reutiliza getInstance para mantener la misma configuracion.
    // @ApplicationContext = Hilt entrega el contexto de la aplicacion.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    // (Yair) DAO de citas, que sale de la base de datos
    @Provides
    fun provideAppointmentDao(database: AppDatabase): AppointmentDao {
        return database.appointmentDao()
    }
}
