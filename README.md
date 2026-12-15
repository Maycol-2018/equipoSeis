# DogApp

**DogApp** es una agenda de citas para una veterinaria, hecha como aplicación nativa Android en Kotlin.
El administrador ingresa a la app, ve la lista de citas agendadas y puede crear, consultar, editar y eliminar
citas. Las citas se guardan en la nube con **Firebase Firestore** y cada una muestra una foto del perro según
su raza, obtenida desde la API pública [dog.ceo](https://dog.ceo/dog-api/).

Proyecto del curso *Desarrollo de Aplicaciones para Dispositivos Móviles* — Universidad del Valle.

- **Miniproyecto 1:** app con base de datos local (Room).
- **Miniproyecto 2 (versión 2.0):** Splash, migración de las citas a **Firestore**, autenticación con
  **Firebase**, inyección de dependencias con **Dagger Hilt** y pruebas unitarias con **JUnit + Mockito**.

## ¿Qué hace la app?

| Pantalla | Historia de usuario | Qué permite |
|---|---|---|
| Splash | HU0.1 | Mostrar el perro animado y el nombre de la app durante 5 segundos al abrirla. |
| Login | HU1 | Ingresar a la app. |
| Home Administrador de Citas | HU2 | Ver todas las citas guardadas, con foto, nombre, síntoma y turno. |
| Nueva Cita | HU3 | Registrar una cita: mascota, raza (sugerida desde la API), propietario, teléfono y síntoma. |
| Detalle de la Cita | HU4 | Ver toda la información de una cita y eliminarla o ir a editarla. |
| Editar Cita | HU5 | Modificar nombre, raza, propietario y teléfono de una cita existente. |

### Flujo de uso

```text
Splash (5 segundos)
   │
   ▼
Login ──(atrás)──► sale de la app (no vuelve al Splash)
   │ ingreso correcto
   ▼
Home Administrador de Citas ──(botón +)──► Nueva Cita ──(Guardar)──► Home
   │ tocar una cita
   ▼
Detalle de la Cita ──(botón rosado)──► elimina la cita y vuelve al Home
   │ botón azul
   ▼
Editar Cita ──(Editar Cita)──► actualiza la cita y vuelve al Home
            ──(flecha atrás)──► vuelve al Detalle
```

- Desde el Home, el botón atrás del teléfono envía la app al escritorio (no regresa al Login).
- La lista del Home y el Detalle se actualizan solos cuando se crea, edita o elimina una cita, porque
  escuchan los cambios de Firestore en tiempo real.

## Detalle de cada pantalla

### HU0.1 · Splash
- Primera pantalla de la app (`startDestination` del `nav_graph.xml`).
- Fondo azul oscuro y sin barras: se ocultan la barra de estado y la de navegación mientras se muestra.
- Ícono del perro animado en el centro: salta y se balancea (`res/anim/splash_dog_bounce.xml`).
- Texto `DogApp` en blanco debajo del ícono, con la misma fuente del Login.
- A los 5 segundos navega al Login. La acción usa `popUpTo` + `popUpToInclusive`, así que el Splash sale de
  la pila y el botón atrás desde el Login cierra la app.

### HU1 · Login
- Fondo gris oscuro, sin toolbar.
- Cabeza de perro con fondo transparente arriba a la derecha y título `DogApp` con fuente externa (`Lilita One`).
- Ícono propio de la aplicación.
- **Login y Registro** con email y contraseña (solo números, máx. 6) usando **Firebase Authentication**.
- Los botones Login y Regístrate se habilitan solo con ambos campos llenos. Si falla aparece
  "Login incorrecto" o "Error en el registro"; si funciona, abre el Home sin poder volver al Login.
- Sigue MVVM: `LoginFragment` → `LoginViewModel` (estados `AuthState`) → `AuthRepository` → `FirebaseAuth`.

### HU2 · Home Administrador de Citas
- Header gris oscuro con la esquina inferior izquierda curva, título "Administrador de Citas" y logo de DogApp.
- `RecyclerView` con tarjetas blancas redondeadas: foto circular de la mascota (Glide), nombre, síntoma y turno.
- Botón flotante rosado `#F05861` que abre Nueva Cita. Cada tarjeta abre el Detalle de la Cita.
- La lista se lee de Firestore en tiempo real, ordenada por turno. Mientras llega la primera lectura se
  muestra un loading, y si no hay citas aparece "No hay citas agendadas".

### HU3 · Nueva Cita
- Toolbar oscura con esquinas inferiores curvas, título centrado y flecha rosada.
- Campos Material con hint que sube al enfocar y borde morado: nombre (máx. 15), raza, propietario (máx. 30)
  y teléfono (solo números, máx. 10).
- La raza es un `AutoCompleteTextView` que sugiere razas desde la 2.ª letra (API `breeds/list/all`).
- Lista de síntomas fija; si no se elige ninguno aparece "Selecciona un síntoma".
- Botón "Guardar Cita" inactivo hasta llenar los 4 campos. Al guardar, se pide una foto de la raza
  (API `breed/{raza}/images/random`), se guarda en Firestore y se vuelve al Home.

### HU4 · Detalle de la Cita
- Toolbar oscura con el nombre de la mascota y flecha rosada que vuelve al Home.
- Tarjeta con la foto de la mascota montada sobre una tarjeta blanca con: turno, raza en negro bold, síntoma,
  línea rosada, propietario y teléfono.
- La información viene de Firestore: se busca el documento con el `appointmentId` que envía el Home.
- Botón flotante rosado: elimina el documento de Firestore y vuelve al Home (sin diálogo de confirmación).
- Botón flotante azul oscuro: abre Editar Cita enviando el `appointmentId`.

### HU5 · Editar Cita
- Mismo diseño de formulario que Nueva Cita, con el título "Editar Cita" y los datos actuales precargados
  desde Firestore.
- Botón "Editar Cita" inactivo hasta que los 4 campos estén llenos; al habilitarse el texto queda blanco bold.
- Al editar, actualiza el documento en Firestore y vuelve al Home. Si cambió la raza, se pide una foto nueva
  de esa raza; si no, se conserva la foto anterior.

## Arquitectura

La app usa **MVVM con Repository** y **Dagger Hilt** para la inyección de dependencias. Cada capa solo habla
con la que tiene debajo:

```text
Fragment (View)        muestra la pantalla y escucha los eventos del usuario  (@AndroidEntryPoint)
      │ observa LiveData / llama funciones
      ▼
AppointmentViewModel / LoginViewModel    estado de la pantalla y corrutinas   (@HiltViewModel)
      │
      ▼
AppointmentRepository / AuthRepository   acceso a los datos                  (@Inject constructor)
      │
      ├──► Firebase Firestore      colección "appointments" en la nube
      ├──► Firebase Authentication login y registro con email y password
      └──► Retrofit (ApiService)   API REST dog.ceo
```

- Hilt crea el Repository y el ViewModel. Las dependencias que no puede construir solo (Retrofit,
  `ApiService`, `FirebaseFirestore` y `FirebaseAuth`) se declaran en `di/AppModule.kt`.
- Los Fragments **no** acceden a Firestore ni a Retrofit directamente.
- El Repository escucha Firestore con `addSnapshotListener` dentro de un `callbackFlow`; el ViewModel lo
  convierte a `LiveData`, por eso las pantallas se actualizan solas.
- Las operaciones de Firebase se esperan con `.await()` dentro de corrutinas (`viewModelScope`).
- El guardado y la edición publican su estado con `SaveState` (`Idle`, `Loading`, `Success`, `Error`) para
  mostrar el círculo de carga y los mensajes.

### Estructura del código

```text
app/src/main/java/com/example/dogapp/
├── DogApplication.kt                @HiltAndroidApp: punto de partida de Hilt
├── MainActivity.kt                  Activity única que aloja el NavHostFragment
├── di/
│   └── AppModule.kt                 provee Retrofit, ApiService, FirebaseFirestore y FirebaseAuth
├── model/
│   ├── Appointment.kt               documento de una cita en Firestore
│   ├── BreedsResponse.kt            respuesta de la API con la lista de razas
│   └── BreedImageResponse.kt        respuesta de la API con la foto
├── repository/
│   ├── AppointmentRepository.kt     une Firestore y la API
│   └── AuthRepository.kt            login y registro con Firebase Authentication
├── utils/
│   └── Constants.kt                 URL base y endpoints de dog.ceo
├── view/
│   ├── adapter/AppointmentAdapter.kt
│   └── fragment/
│       ├── SplashFragment.kt              HU0.1
│       ├── LoginFragment.kt               HU1
│       ├── HomeAdminFragment.kt           HU2
│       ├── NewAppointmentFragment.kt      HU3
│       ├── AppointmentDetailFragment.kt   HU4
│       └── EditAppointmentFragment.kt     HU5
├── viewmodel/
│   ├── AppointmentViewModel.kt
│   ├── LoginViewModel.kt
│   ├── AuthState.kt
│   └── SaveState.kt
└── webservice/
    └── ApiService.kt                endpoints de Retrofit

app/src/test/java/com/example/dogapp/viewmodel/
├── AppointmentViewModelTest.kt      pruebas de AppointmentViewModel (JUnit + Mockito)
└── LoginViewModelTest.kt            pruebas de LoginViewModel (JUnit + Mockito)
```

La navegación entre pantallas está en `app/src/main/res/navigation/nav_graph.xml` (Navigation Component,
una sola Activity con Fragments).

### Modelo de datos (Firestore)

Cada cita es un documento de la colección `appointments`:

```kotlin
data class Appointment(
    @DocumentId
    val id: String = "",                // id del documento en Firestore
    val turno: Long = 0,                // turno que se muestra (# 1, # 2...)
    val petName: String = "",
    val symptomDescription: String = "",
    val petImageName: String = "dog_head",
    val breed: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val petImageUrl: String = ""        // foto de la raza obtenida de dog.ceo
)
```

El turno se asigna con un contador (`counters/appointments`, campo `last`) dentro de una transacción, para que
dos citas creadas al mismo tiempo no reciban el mismo número.

### API REST (dog.ceo)

| Endpoint | Uso |
|---|---|
| `GET breeds/list/all` | Lista de razas para el autocompletado de Nueva y Editar Cita. |
| `GET breed/{raza}/images/random` | Foto aleatoria de la raza elegida. |
| `GET breeds/image/random` | Foto aleatoria general, de respaldo si la raza no tiene foto. |

## Pruebas unitarias

Se prueban con **JUnit 4** y **Mockito** el 100 % de los métodos públicos de cada ViewModel. Los
Repositories son *mocks*, así que se prueba solo la lógica del ViewModel, sin Firebase ni internet.

| Clase de prueba | Métodos cubiertos |
|---|---|
| `AppointmentViewModelTest` | `appointments`, `loadBreeds`, `saveAppointment`, `getAppointment`, `deleteAppointment`, `updateAppointment` |
| `LoginViewModelTest` | `isFormValid`, `login`, `register`, `resetState` |

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Tecnologías

- **Kotlin** y layouts **XML** con **View Binding**
- **Navigation Component** (Fragments)
- **Dagger Hilt** (inyección de dependencias) con **KSP**
- **Firebase Firestore** y **Firebase Authentication**
- **ViewModel**, **LiveData**, **Flow** y **Coroutines**
- **Retrofit** + **Gson** para la API REST
- **Glide** para cargar las fotos
- **Lottie** y animaciones XML (`res/anim`)
- **JUnit 4**, **Mockito** y **kotlinx-coroutines-test** para las pruebas
- **Material Components** (TextInputLayout, MaterialButton, MaterialCardView)

Requisitos: Android 7.0 (API 24) o superior. Compila con `targetSdk 37`.

## Cómo ejecutar

1. Abrir la carpeta del proyecto en Android Studio (JDK 17 o superior) y esperar el *Gradle Sync*.
2. Verificar que exista `app/google-services.json` (configuración del proyecto de Firebase). Si se usa otro
   proyecto de Firebase: registrar la app Android con el paquete `com.example.dogapp`, descargar su
   `google-services.json` en `app/`, habilitar **Authentication → Email/Password** y crear la base de
   **Cloud Firestore** (colecciones `appointments` y `counters`, se crean solas al guardar la primera cita).
3. Ejecutar la configuración `app` en un dispositivo o emulador con internet, o desde la terminal:

```powershell
.\gradlew.bat :app:assembleDebug
```

La app necesita internet para leer y guardar citas en Firestore, sugerir razas y descargar las fotos.

## Trabajo en equipo

Cada integrante trabaja en su propia rama creada desde `develop` y la integra con un Pull Request.

| Rama | Historias de usuario |
|---|---|
| `maycol` | HU1 Login y HU2 Home (Sprint 1) |
| `yair` | HU3 Nueva Cita (Sprint 1) |
| `allan` | HU4 Detalle de la Cita (Sprint 1) |
| `joel` | HU5 Editar Cita (Sprint 1) |
| `yair-hu3-*` | Migración de HU3 a Firestore (Sprint 2) |
| `joel-sprint2` | HU2 Home con Firestore, Hilt en Login, pruebas unitarias, limpieza y README (Sprint 2) |
| `maycol` | HU1 Login y Registro con Firebase Authentication (Sprint 2) |
| `allan-sprint2` | HU0.1 Splash y cierre de HU5 en Firestore (Sprint 2) |

Los commits siguen *Conventional Commits* en inglés y mencionan la HU:

```text
feat(splash): show Splash for 5 seconds then open Login without returning to Splash (HU0.1)
feat(detail): show selected appointment and delete it from Room returning to Home (HU4)
refactor: remove unused placeholder layout and strings left from Sprint 1 (HU5)
docs: describe the project in the README
```
