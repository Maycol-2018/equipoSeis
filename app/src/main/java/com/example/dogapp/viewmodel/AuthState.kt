package com.example.dogapp.viewmodel

// (Joel) HU1: estados del Login/Registro que observa LoginFragment
sealed class AuthState {
    // Todavia no se ha intentado ingresar
    object Idle : AuthState()

    // Esperando la respuesta de Firebase: se muestra el loading y se bloquean los botones
    object Loading : AuthState()

    // Ingreso o registro correcto: se navega al Home (HU2)
    object Success : AuthState()

    // Fallo: el Fragment muestra el Toast con el mensaje indicado
    data class Error(val messageResId: Int) : AuthState()
}
