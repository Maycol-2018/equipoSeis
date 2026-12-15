package com.example.dogapp.model

import com.google.firebase.firestore.DocumentId

// (Yair) Firestore (Proyecto II): la cita ya no es una entidad de Room, ahora es un documento de
// la coleccion "appointments" en Firestore. Todos los campos tienen valor por defecto porque
// Firestore necesita un constructor vacio para convertir el documento en este objeto.
data class Appointment(

    // (Yair) Id del documento en Firestore (texto). @DocumentId hace que Firestore lo llene solo
    // al leer el documento. Se usa para buscar, editar y eliminar la cita.
    @DocumentId
    val id: String = "",

    // (Yair) El "turno" que se muestra en el Home (# 1, # 2...). Antes era el id autogenerado
    // de Room; ahora lo asigna el Repository con un contador en Firestore.
    val turno: Long = 0,

    val petName: String = "",
    val symptomDescription: String = "",
    val petImageName: String = "dog_head",

    // (Yair) HU3: datos que se capturan en "Nueva Cita"
    // Raza elegida en el AutoCompleteTextView (viene de la API dog.ceo)
    val breed: String = "",
    // Nombre del propietario (max. 30 caracteres en el formulario)
    val ownerName: String = "",
    // Telefono de contacto (solo numeros, max. 10)
    val ownerPhone: String = "",
    // URL de la foto de la raza que devuelve la API; Glide la carga en el Home
    val petImageUrl: String = ""
)
