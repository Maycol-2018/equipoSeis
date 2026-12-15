package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.R
import com.example.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// (Joel) HU1 + Hilt (Proyecto II): ViewModel del Login y Registro. Hilt le entrega el AuthRepository.
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    // (Joel) HU1 Criterios 8, 9, 12 y 13: Login y Registrate solo se habilitan con ambos campos llenos
    fun isFormValid(email: String, password: String): Boolean =
        email.isNotBlank() && password.isNotBlank()

    // (Joel) HU1 Criterios 10 y 11
    fun login(email: String, password: String) {
        authenticate(R.string.login_incorrect) { authRepository.login(email.trim(), password) }
    }

    // (Joel) HU1 Criterios 14 y 15
    fun register(email: String, password: String) {
        authenticate(R.string.register_error) { authRepository.register(email.trim(), password) }
    }

    private fun authenticate(errorMessage: Int, request: suspend () -> Boolean) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            _authState.value = if (request()) AuthState.Success else AuthState.Error(errorMessage)
        }
    }

    // (Joel) El Fragment lo llama despues de navegar o mostrar el Toast, para no repetirlo al rotar
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
