# Oportunidades Atenas · DSY1105

App Android para el caso **"Gestión móvil de oportunidades y activaciones corporativas"** de la Agencia Atenas. Permite al equipo comercial centralizar las oportunidades de participar en eventos corporativos, ferias y actividades municipales: registrarlas, priorizarlas, hacer seguimiento de cada gestión y recibir alertas internas para actuar con anticipación.

Las **oportunidades y su historial** se guardan en un **microservicio Spring Boot + MySQL** (consumido con **Retrofit**), y el detalle muestra los **feriados de Chile** del mes del evento desde una **API externa**.

> Todos los datos son **ficticios**: usuarios, organizaciones, contactos, costos y resultados.

## Integrante

| Nombre | Rol en el proyecto |
|---|---|
| Vicente Aranda | Desarrollo completo: app Android, microservicio Spring Boot, pruebas unitarias y APK firmado |

## Planificación y repositorios

- **Trello:** (https://trello.com/invite/b/6b233edc413d22df46296dd0/ATTI538c2e7a663c0ee4e406330f7d594a5dAB29F7CB/oportunidades-atenas-dsy1105)
- **Frontend (esta app):** https://github.com/viarandan/PRUEBA2
- **Backend (microservicio):** https://github.com/viarandan/oportunidades-atenas-backend

## Funcionalidades

**Ejecutivo comercial**
- Iniciar sesión con una cuenta ficticia y ver su perfil (correo, zona).
- Inicio con indicadores (en gestión, confirmadas, realizadas, descartadas) y **alertas internas**: eventos próximos (7 días), seguimientos atrasados, oportunidades sin contacto, propuestas sin respuesta y resultados pendientes (eventos confirmados que ya pasaron).
- Registrar (POST) y **editar** (PUT) oportunidades: nombre, tipo, organización, **contacto de esa organización**, fecha, horario, comuna, región, público esperado, prioridad, condiciones, **costo referencial ficticio**, observaciones y **foto del afiche o del lugar** (cámara o galería).
- Detalle de la oportunidad: cambiar el estado (PUT) y ver el **historial** de gestiones (acciones y cambios de estado), y los **feriados del mes del evento** (API externa), con aviso si el evento cae en feriado.
- Registrar acciones de seguimiento (POST) con resultado y próxima acción.
- Registrar el **resultado de la activación** (PUT) de una participación confirmada: fecha de realización, activación realizada o cancelada, asistentes, contactos generados, interesados, inscripciones, evaluación y aprendizajes (datos ficticios).
- Buscar y filtrar oportunidades por texto (nombre, organización, comuna, región, fecha, responsable), estado, prioridad y tipo.
- Registrar organizaciones y contactos corporativos ficticios (cargo y área).
- **Escanear el código QR** de un afiche, invitación o publicación de un evento con la cámara (CameraX + ML Kit). El contenido leído se puede usar para crear una oportunidad nueva: queda como fuente en las observaciones.

**Supervisor comercial**
- Ve **todas** las oportunidades del equipo (el ejecutivo solo ve las suyas).
- Asigna o cambia el ejecutivo responsable.
- Es el único que puede **descartar** una oportunidad.
- Es el único que puede **eliminar** una oportunidad (DELETE), con confirmación.

**Reglas del servidor:** una oportunidad cerrada (descartada, realizada o cancelada) ya no se edita ni recibe acciones (409); el resultado solo se registra en una participación confirmada; los cambios de estado y los resultados quedan registrados solos en el historial.

**Estados de carga, éxito y error:** mientras se consultan los datos del microservicio se muestra un indicador de carga; si sale bien se ven los datos o un mensaje verde; si el servidor está apagado, un mensaje con el botón **Reintentar**. Al volver a una pantalla (`ON_RESUME`) los datos se piden de nuevo al servidor.

## Pantallas (11)

Login · Inicio (perfil, indicadores y alertas) · Oportunidades (búsqueda, filtros e historial) · Formulario de oportunidad (crear/editar) · Detalle (estado, feriados, resultado e historial) · Registrar acción · Resultado de la activación · Organizaciones y contactos · Nueva organización · Nuevo contacto · Escanear QR

## ¿Qué se guarda dónde?

| Microservicio (Spring Boot + MySQL) | Room (en el teléfono) | API externa (solo lectura) |
|---|---|---|
| Oportunidades, historial de seguimientos y resultados de activaciones | Usuarios y login, organizaciones, contactos | Feriados de Chile (Nager.Date) |

- **Room:** 3 tablas (`usuarios`, `organizaciones`, `contactos`) con `id` autogenerado y la clave foránea `contactos.organizacionId → organizaciones` (CASCADE).
- **MySQL:** tablas `oportunidades` y `seguimientos` (`seguimientos.oportunidad_id → oportunidades`).
- Los datos del servidor traen solo ids (`organizacionId`, `responsableId`, `usuarioId`). Los repositorios de la app buscan los nombres en Room y los juntan en `OportunidadConNombres` y `SeguimientoConUsuario`. Los feriados **no se guardan** ni se mezclan con nuestros datos: solo se muestran.

## Endpoints

### Microservicio propio (Spring Boot) · `http://10.0.2.2:8080/`

`10.0.2.2` es el computador visto desde el emulador. Desde el navegador del PC es `http://localhost:8080/`.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/oportunidades` | Todas (supervisor) |
| GET | `/oportunidades?responsableId=2` | Solo las del ejecutivo |
| GET | `/oportunidades/{id}` | Detalle y formulario de edición |
| POST | `/oportunidades` | Crear oportunidad |
| PUT | `/oportunidades/{id}` | Editar oportunidad |
| PUT | `/oportunidades/{id}/estado` | Cambiar estado (queda en el historial) |
| PUT | `/oportunidades/{id}/resultado` | Registrar o corregir el resultado de la activación |
| DELETE | `/oportunidades/{id}` | Eliminar (solo supervisor) |
| GET | `/seguimientos?oportunidadId=1` | Historial de una oportunidad |
| POST | `/seguimientos` | Registrar una acción |

Los JSON de ejemplo están en el README del backend.

### API externa · Nager.Date (pública, sin clave)

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | Feriados de Chile del año; la app muestra solo los del mes del evento |

## Estructura (MVVM)

```
cl/duoc/oportunidades_atenas/
├── MainActivity.kt          → Dependencias.iniciar() + Tema + Navegacion()
├── model/                   → entidades Room, modelos del microservicio, estados y clases "ConNombres"
├── data/
│   ├── remote/              → RetrofitClient, OportunidadApi, SeguimientoApi, FeriadosApi, Respuestas
│   ├── *Dao.kt, AppDatabase → Room (datos locales)
│   ├── *Repository.kt       → juntan microservicio + Room
│   ├── Dependencias.kt      → crea los repositorios una vez
│   └── Sesion.kt, DatosDePrueba.kt
├── navigation/              → Rutas.kt y Navegacion.kt
├── ui/
│   ├── theme/               → Color (paleta + colores semánticos), Type, Theme
│   ├── componentes/         → BarraSuperior y composables reutilizables
│   ├── login/  inicio/  oportunidades/  formoportunidad/  detalle/
│   ├── seguimiento/  resultado/  organizaciones/  formorganizacion/  formcontacto/
│   ├── feriados/            → FeriadosUiState, FeriadosViewModel y SeccionFeriados (API externa)
│   └── qr/                  → QrScannerScreen + QrViewModel (LiveData)
└── util/                    → Validaciones, Fechas, Alertas, Mensajes, CamaraUtils, QrScanner, CameraPermissionHelper
```

Patrón **MVVM**: cada pantalla tiene `XxxScreen` (Compose), `XxxViewModel` (lógica de presentación) y `XxxUiState` (solo el estado, en un `StateFlow`). Los composables reutilizables (`Cargando`, `ErrorConexion`, `ConfirmarEliminar`, tarjetas...) están en `ui/componentes`. El ViewModel recibe sus repositorios por parámetro (con valor por defecto), así en las pruebas se le pueden pasar fakes.

## Requisitos de la evaluación

| Requisito | Dónde está |
|---|---|
| Interfaz organizada y navegación clara | 11 pantallas con Scaffold, TopAppBar y flecha de volver (`navigation/`) |
| Formularios validados con íconos y mensajes | `isError`, `supportingText` y `trailingIcon = { IconoError() }` en todos los campos |
| Validaciones manejadas desde la lógica | `util/Validaciones.kt` (funciones Boolean) + ViewModel |
| Animaciones funcionales | `AnimatedVisibility` (alertas, mensajes, foto), `animateColorAsState` (botones de foto) y `Crossfade` (estado) |
| Estructura modular y persistencia | MVVM con StateFlow + Room (local) + microservicio (remoto) |
| Microservicio con base de datos activa | Backend Spring Boot + MySQL (repositorio aparte) |
| Integración app ↔ microservicio, CRUD en tiempo real | Retrofit en `data/remote/`; recarga en `ON_RESUME` |
| API externa sin interferir con datos propios | `FeriadosApi` + `ui/feriados/` (solo se muestra) |
| Pruebas unitarias ≥ 80 % | `app/src/test` (JUnit 4 + fakes), Kover |
| APK firmado | `keystore/`, `signingConfigs` en `app/build.gradle.kts` |
| Al menos dos recursos nativos | Galería (Photo Picker), cámara para fotos (`TakePicture` + FileProvider) y cámara para leer QR (CameraX + ML Kit, con permiso `CAMERA` pedido en tiempo de ejecución) |

## Cómo ejecutar

1. **Backend:** tener MySQL encendido (XAMPP o Laragon) y ejecutar el proyecto `oportunidades-atenas-backend` en IntelliJ (`OportunidadesAtenasBackendApplication`). La base `oportunidades_atenas` se crea sola con 5 oportunidades de ejemplo. Probar `http://localhost:8080/oportunidades` en el navegador.
2. **App:** abrir este proyecto en Android Studio (File → Open), esperar el Gradle Sync y ejecutar en un **emulador** (▶ Run).
3. **Si la app ya estaba instalada** con la versión anterior: desinstalarla primero (la base Room cambió).
4. En el login, tocar una cuenta de prueba y luego **Ingresar**.

Contraseña de todas las cuentas: `12345678`.

| Perfil | Nombre | Correo | Zona | Para probar |
|---|---|---|---|---|
| Supervisor | Camila Rojas | `camila.rojas@atenas.cl` | Santiago | Ve todas las oportunidades, reasigna responsable, descarta |
| Supervisor | Andrés Morales | `andres.morales@atenas.cl` | Valparaíso | Segundo supervisor |
| Ejecutivo | Diego Soto | `diego.soto@atenas.cl` | Santiago | Tiene 2 oportunidades (una con historial) |
| Ejecutivo | Valentina Muñoz | `valentina.munoz@atenas.cl` | Valparaíso | Tiene 3 oportunidades: una confirmada (registrar su resultado) y una ya realizada |
| Ejecutivo | Ignacio Vera | `ignacio.vera@atenas.cl` | Concepción | Para que el supervisor le reasigne una oportunidad |
| Ejecutivo | Fernanda Castillo | `fernanda.castillo@atenas.cl` | Santiago | Sin oportunidades: lista vacía |

**Probar el lector QR en el emulador:** en Device Manager → editar el emulador → *Show Advanced Settings* → Camera **Back: Webcam0** (usa la cámara del computador). Luego mostrar un código QR frente a la cámara. La primera vez la app pide el permiso de cámara.

Para volver a los datos iniciales: desinstalar la app (Room) y borrar la base `oportunidades_atenas` en MySQL (el backend la vuelve a crear).

## Pruebas unitarias y cobertura

- **JUnit 4** con el patrón *Arrange – Act – Assert*, en `app/src/test`.
- No se usa internet ni base de datos real: los ViewModel y repositorios reciben **fakes** (`fakes/`), que son un microservicio falso, una API de feriados falsa y DAOs de Room falsos con listas en memoria. `Escenario` arma los mismos datos que `DatosDePrueba` y el `DataInitializer` del backend.
- `MainDispatcherRule` reemplaza el hilo principal para poder probar `viewModelScope`.
- **Kover** mide la cobertura de la lógica: validaciones, fechas, alertas, sesión, repositorios y ViewModels.

```
./gradlew :app:testDebugUnitTest          → ejecutar las pruebas
./gradlew :app:koverHtmlReportDebug       → reporte en app/build/reports/kover/htmlDebug/index.html
```

## APK firmado

| Elemento | Valor |
|---|---|
| Keystore | `keystore/oportunidades-atenas.jks` (clave **solo de demostración académica**) |
| Alias | `atenas` |
| Contraseñas | En `keystore.properties` (fuera de Git). En el repo está `keystore.properties.ejemplo` |
| Versión | `versionCode = 1`, `versionName = "1.0"` |
| APK | `apk/OportunidadesAtenas-v1.0-build1.apk` |

**Pasos para generar el APK firmado**

1. Crear el keystore en Android Studio: *Build → Generate Signed App Bundle or APK → APK → Create new...* (se guarda en `keystore/`).
2. Copiar `keystore.properties.ejemplo` con el nombre `keystore.properties`. `app/build.gradle.kts` lo lee y configura `signingConfigs` para `release`.
3. Generar el APK con nombre versionado:
   ```
   .\gradlew :app:exportarApkRelease
   ```
   Queda en `app/build/apk-exportadas/OportunidadesAtenas-v1.0-build1.apk`.
4. Verificar la firma (Android SDK → build-tools):
   ```
   apksigner verify --verbose --print-certs OportunidadesAtenas-v1.0-build1.apk
   ```
5. Instalar y probar en el emulador: `adb install -r OportunidadesAtenas-v1.0-build1.apk`.

Para publicar una versión nueva sin perder los datos se sube `versionCode` y se firma con **la misma** clave.

**Evidencia**

![APK y archivo .jks](docs/apk-y-jks.png)

![Verificación con apksigner](docs/apksigner.png)

## Pendiente para la siguiente etapa

- Mapa con ubicaciones ficticias y notificaciones locales.
- Autenticación de usuarios en el microservicio (hoy el login es local).
