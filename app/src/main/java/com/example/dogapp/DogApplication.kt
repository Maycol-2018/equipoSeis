package com.example.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// (Yair) Clase Application del proyecto. @HiltAndroidApp le dice a Hilt que
// genere el contenedor de dependencias de toda la app (Proyecto II).
@HiltAndroidApp
class DogApplication : Application()