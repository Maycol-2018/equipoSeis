package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.model.Appointment
import com.example.dogapp.repository.AppointmentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

// (Yair) Pruebas unitarias de AppointmentViewModel (Proyecto II, RA-1).
// JUnit4 + Mockito: el Repository es un "mock" (falso), asi se prueba SOLO la logica del ViewModel,
// sin Firebase ni internet. Se prueban sus 5 metodos: loadBreeds, saveAppointment, getAppointment,
// deleteAppointment y updateAppointment.
@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentViewModelTest {

    // (Yair) Hace que LiveData publique sus valores al instante (sin el hilo principal de Android)
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // (Yair) Dispatcher de pruebas: las corrutinas del ViewModel (viewModelScope) se ejecutan en el acto
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var repository: AppointmentRepository
    private lateinit var viewModel: AppointmentViewModel

    // Cita de ejemplo que se reutiliza en varias pruebas
    private val citaEjemplo = Appointment(
        id = "abc123",
        turno = 1,
        petName = "Tobby",
        symptomDescription = "Solo duerme",
        breed = "Chihuahua",
        ownerName = "Yair",
        ownerPhone = "3215469878",
        petImageUrl = "https://images.dog.ceo/breeds/chihuahua/foto.jpg"
    )

    @Before
    fun setUp() {
        // El ViewModel usa viewModelScope (Dispatchers.Main), que en pruebas no existe: se reemplaza
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        // El ViewModel pide la lista de citas apenas se crea, por eso se configura antes
        whenever(repository.observeAppointments()).thenReturn(flowOf(emptyList()))
        viewModel = AppointmentViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- loadBreeds ----------

    @Test
    fun loadBreeds_publicaLaListaDeRazasDelRepository() = runTest {
        val razas = listOf("Akita", "Beagle", "Chihuahua")
        whenever(repository.getBreeds()).thenReturn(razas)

        viewModel.loadBreeds()

        assertEquals(razas, viewModel.breeds.value)
    }

    @Test
    fun loadBreeds_sinInternetPublicaListaVacia() = runTest {
        whenever(repository.getBreeds()).thenReturn(emptyList())

        viewModel.loadBreeds()

        assertTrue(viewModel.breeds.value!!.isEmpty())
    }

    // ---------- saveAppointment ----------

    @Test
    fun saveAppointment_estadoInicialEsIdle() {
        assertEquals(SaveState.Idle, viewModel.saveState.value)
    }

    @Test
    fun saveAppointment_exitoPublicaSuccess() = runTest {
        whenever(repository.createAppointment(any(), any(), any(), any(), any())).thenReturn(1L)

        viewModel.saveAppointment("Tobby", "Chihuahua", "Yair", "3215469878", "Solo duerme")

        assertEquals(SaveState.Success, viewModel.saveState.value)
        // Verifica que el ViewModel le pasó al Repository los datos tal cual
        verify(repository).createAppointment("Tobby", "Chihuahua", "Yair", "3215469878", "Solo duerme")
    }

    @Test
    fun saveAppointment_siFallaPublicaError() = runTest {
        whenever(repository.createAppointment(any(), any(), any(), any(), any()))
            .thenThrow(RuntimeException("Firestore no disponible"))

        viewModel.saveAppointment("Tobby", "Chihuahua", "Yair", "3215469878", "Solo duerme")

        assertEquals(SaveState.Error, viewModel.saveState.value)
    }

    // ---------- getAppointment ----------

    @Test
    fun getAppointment_entregaLaCitaDelRepository() = runTest {
        whenever(repository.observeAppointment("abc123")).thenReturn(flowOf(citaEjemplo))

        var resultado: Appointment? = null
        // observeForever = "escuchar" el LiveData sin necesitar una pantalla
        viewModel.getAppointment("abc123").observeForever { resultado = it }

        assertEquals(citaEjemplo, resultado)
    }

    @Test
    fun getAppointment_citaInexistenteEntregaNull() = runTest {
        whenever(repository.observeAppointment("no-existe")).thenReturn(flowOf(null))

        var resultado: Appointment? = citaEjemplo
        viewModel.getAppointment("no-existe").observeForever { resultado = it }

        assertEquals(null, resultado)
    }

    // ---------- deleteAppointment ----------

    @Test
    fun deleteAppointment_borraYAvisaConAppointmentDeleted() = runTest {
        assertFalse(viewModel.appointmentDeleted.value!!)

        viewModel.deleteAppointment(citaEjemplo)

        verify(repository).deleteAppointment(citaEjemplo)
        assertTrue(viewModel.appointmentDeleted.value!!)
    }

    // ---------- updateAppointment ----------

    @Test
    fun updateAppointment_exitoPublicaSuccess() = runTest {
        viewModel.updateAppointment(citaEjemplo, "Rocky", "Beagle", "Maria", "3001112233")

        verify(repository).updateAppointment(citaEjemplo, "Rocky", "Beagle", "Maria", "3001112233")
        assertEquals(SaveState.Success, viewModel.updateState.value)
    }

    @Test
    fun updateAppointment_siFallaPublicaError() = runTest {
        whenever(repository.updateAppointment(any(), any(), any(), any(), any()))
            .thenThrow(RuntimeException("Firestore no disponible"))

        viewModel.updateAppointment(citaEjemplo, "Rocky", "Beagle", "Maria", "3001112233")

        assertEquals(SaveState.Error, viewModel.updateState.value)
    }

    // ---------- appointments (HU2) ----------

    // (Joel) HU2: el Home recibe la lista que llega de Firestore, ordenada por turno
    @Test
    fun appointments_publicaLaListaDeCitasDelRepository() = runTest {
        val citas = listOf(citaEjemplo, citaEjemplo.copy(id = "def456", turno = 2, petName = "Zeus"))
        whenever(repository.observeAppointments()).thenReturn(flowOf(citas))
        val homeViewModel = AppointmentViewModel(repository)

        homeViewModel.appointments.observeForever { }

        assertEquals(citas, homeViewModel.appointments.value)
    }
}
