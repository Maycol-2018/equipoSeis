package com.example.dogapp.repository

import android.util.Log
import com.example.dogapp.model.Appointment
import com.example.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

// (Yair) Firestore (Proyecto II): el Repository ya no usa Room (AppointmentDao). Ahora guarda y lee
// las citas de Firestore. Hilt le entrega FirebaseFirestore y el ApiService (los provee AppModule).
class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) {

    // (Yair) Coleccion donde viven todas las citas
    private val appointments get() = firestore.collection(COLLECTION)

    // (Yair) HU2: lista de citas en tiempo real. addSnapshotListener avisa cada vez que algo cambia
    // en Firestore (alguien crea, edita o elimina una cita) y el Flow emite la lista nueva.
    // awaitClose quita el listener cuando la pantalla deja de observar (evita fugas de memoria).
    fun observeAppointments(): Flow<List<Appointment>> = callbackFlow {
        val registration = appointments
            .orderBy("turno")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error leyendo citas", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Appointment::class.java) ?: emptyList())
            }
        awaitClose { registration.remove() }
    }

    // (Yair) HU3: pide a la API la lista de razas para el AutoCompleteTextView.
    // Devuelve solo los nombres (las claves del Map), ordenados y con la primera letra en mayuscula.
    // Si falla la red devuelve lista vacia para que la app no se cierre.
    suspend fun getBreeds(): List<String> = withContext(Dispatchers.IO) {
        try {
            apiService.getBreeds().message.keys
                .sorted()
                .map { breed -> breed.replaceFirstChar { it.uppercase() } }
        } catch (e: CancellationException) {
            throw e // una corrutina cancelada no es un error de red: se deja propagar
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // (Yair) HU3: guarda la cita nueva en Firestore.
    // 1) Busca la foto de la raza en la API (Retrofit).
    // 2) En UNA transaccion lee el contador de turnos, le suma 1 y crea el documento. Asi dos
    //    personas que guarden al mismo tiempo no reciben el mismo turno.
    // Devuelve el turno asignado.
    suspend fun createAppointment(
        petName: String,
        breed: String,
        ownerName: String,
        ownerPhone: String,
        symptom: String
    ): Long {
        val imageUrl = getBreedImageUrl(breed)
        val counterRef = firestore.collection(COUNTERS).document(COUNTER_DOC)
        val newRef = appointments.document() // Firestore genera el id del documento nuevo

        return firestore.runTransaction { transaction ->
            val lastTurn = transaction.get(counterRef).getLong("last") ?: 0L
            val turn = lastTurn + 1
            transaction.set(counterRef, mapOf("last" to turn))
            transaction.set(
                newRef,
                hashMapOf(
                    "turno" to turn,
                    "petName" to petName,
                    "symptomDescription" to symptom,
                    "petImageName" to "dog_head",
                    "breed" to breed,
                    "ownerName" to ownerName,
                    "ownerPhone" to ownerPhone,
                    "petImageUrl" to imageUrl
                )
            )
            turn
        }.await()
    }

    // (Allan) HU4: la cita seleccionada en el Home, para mostrar su detalle.
    // (Yair) Ahora se busca por el id (texto) del documento en Firestore. Si el documento no
    // existe (por ejemplo, justo despues de eliminarlo) emite null.
    fun observeAppointment(id: String): Flow<Appointment?> = callbackFlow {
        val registration = appointments.document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error leyendo la cita $id", error)
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(Appointment::class.java))
            }
        awaitClose { registration.remove() }
    }

    // (Allan) HU4: elimina la cita. (Yair) Ahora se borra el documento de Firestore.
    suspend fun deleteAppointment(appointment: Appointment) {
        appointments.document(appointment.id).delete().await()
    }

    // (Joel) HU5: guarda los datos editados de una cita.
    // Si la raza cambio, se pide a la API una foto de la nueva raza; si es la misma, se deja la foto que ya tenia.
    // El sintoma y el turno no se editan, asi que se conservan de la cita original.
    // (Yair) Ahora se actualiza el documento en Firestore (update solo cambia esos campos).
    suspend fun updateAppointment(
        appointment: Appointment,
        petName: String,
        breed: String,
        ownerName: String,
        ownerPhone: String
    ) {
        val sameBreed = breed.equals(appointment.breed, ignoreCase = true)
        val imageUrl = if (sameBreed && appointment.petImageUrl.isNotBlank()) {
            appointment.petImageUrl
        } else {
            getBreedImageUrl(breed)
        }
        appointments.document(appointment.id).update(
            mapOf(
                "petName" to petName,
                "breed" to breed,
                "ownerName" to ownerName,
                "ownerPhone" to ownerPhone,
                "petImageUrl" to imageUrl
            )
        ).await()
    }

    // (Yair) HU3: foto de la raza elegida; si la API no la encuentra usa una foto aleatoria general.
    // Si tambien falla (sin internet) devuelve "" y la cita se guarda igual, con la imagen por defecto.
    private suspend fun getBreedImageUrl(breed: String): String = withContext(Dispatchers.IO) {
        try {
            apiService.getBreedImage(breed.trim().lowercase()).message
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                apiService.getRandomImage().message
            } catch (e2: CancellationException) {
                throw e2
            } catch (e2: Exception) {
                e2.printStackTrace()
                ""
            }
        }
    }

    private companion object {
        const val TAG = "AppointmentRepository"
        const val COLLECTION = "appointments"
        // (Yair) Documento "counters/appointments" con el campo "last" = ultimo turno asignado
        const val COUNTERS = "counters"
        const val COUNTER_DOC = "appointments"
    }
}
