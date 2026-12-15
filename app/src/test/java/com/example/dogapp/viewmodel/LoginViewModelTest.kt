package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.R
import com.example.dogapp.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

// (Joel) Pruebas unitarias de LoginViewModel (Proyecto II, RA-1). El AuthRepository es un mock,
// asi se prueba la logica del ViewModel sin Firebase. Cubre sus 4 metodos:
// isFormValid, login, register y resetState.
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock()
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- isFormValid ----------

    @Test
    fun isFormValid_conEmailYPassword_esVerdadero() {
        assertTrue(viewModel.isFormValid("joel@gmail.com", "123456"))
    }

    @Test
    fun isFormValid_conAlgunCampoVacio_esFalso() {
        assertFalse(viewModel.isFormValid("", "123456"))
        assertFalse(viewModel.isFormValid("joel@gmail.com", "  "))
    }

    // ---------- login ----------

    @Test
    fun login_exitoso_publicaSuccess() = runTest {
        whenever(authRepository.login("joel@gmail.com", "123456")).thenReturn(true)

        viewModel.login(" joel@gmail.com ", "123456")

        verify(authRepository).login("joel@gmail.com", "123456")
        assertEquals(AuthState.Success, viewModel.authState.value)
    }

    @Test
    fun login_fallido_publicaErrorLoginIncorrecto() = runTest {
        whenever(authRepository.login("joel@gmail.com", "000000")).thenReturn(false)

        viewModel.login("joel@gmail.com", "000000")

        assertEquals(AuthState.Error(R.string.login_incorrect), viewModel.authState.value)
    }

    // ---------- register ----------

    @Test
    fun register_exitoso_publicaSuccess() = runTest {
        whenever(authRepository.register("nuevo@gmail.com", "123456")).thenReturn(true)

        viewModel.register("nuevo@gmail.com", "123456")

        assertEquals(AuthState.Success, viewModel.authState.value)
    }

    @Test
    fun register_usuarioExistente_publicaErrorEnElRegistro() = runTest {
        whenever(authRepository.register("joel@gmail.com", "123456")).thenReturn(false)

        viewModel.register("joel@gmail.com", "123456")

        assertEquals(AuthState.Error(R.string.register_error), viewModel.authState.value)
    }

    // ---------- resetState ----------

    @Test
    fun resetState_vuelveAIdle() = runTest {
        whenever(authRepository.login("joel@gmail.com", "123456")).thenReturn(true)
        viewModel.login("joel@gmail.com", "123456")

        viewModel.resetState()

        assertEquals(AuthState.Idle, viewModel.authState.value)
    }
}
