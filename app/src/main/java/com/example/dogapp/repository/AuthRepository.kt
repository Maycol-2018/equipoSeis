package com.example.dogapp.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// (Joel) HU1 + Hilt (Proyecto II): el Login ya no llama a Firebase Authentication desde el Fragment.
// Este Repository recibe FirebaseAuth por Hilt (lo provee AppModule) y devuelve true/false,
// asi el LoginViewModel no conoce Firebase y se puede probar con Mockito.
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    // (Joel) HU1 Criterios 10 y 11: true si Firebase encuentra el usuario con ese email y password
    suspend fun login(email: String, password: String): Boolean = runAuth {
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
    }

    // (Joel) HU1 Criterios 14 y 15: true si el registro fue exitoso; false si el email ya existe
    // o Firebase rechaza los datos
    suspend fun register(email: String, password: String): Boolean = runAuth {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
    }

    private suspend fun runAuth(block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // (Joel) Deja en Logcat el motivo real (contraseña corta, email repetido, sin internet...)
        Log.w(TAG, "Firebase Authentication fallo", e)
        false
    }

    private companion object {
        const val TAG = "AuthRepository"
    }
}
