# Southbound Field (Proyecto Lince)

**Southbound Field** es una aplicación móvil nativa en Android diseñada para la gestión, control operativo y trazabilidad en tiempo real del transporte y excursiones en la Zona Sur de Chile (Puerto Varas, Puerto Montt, Ensenada, etc.). La herramienta optimiza la coordinación diaria entre **Drivers (Conductores)**, **Guías** y **Coordinadores**, sustituyendo planillas físicas por un flujo digital fluido, reactivo y con soporte **offline-first**.

---

## Integrantes del Equipo (SyntaxSouls)
- **Sección:** 003D
- **Benjamin Montoya** — Líder de equipo
- **Deiner Quero** — Desarrollador
- **Matias Jeldres** — Desarrollador
- **Victor Huenchucheo** — Desarrollador

---

## Problemática Identificada

Las empresas de turismo y transporte de pasajeros enfrentan retrasos, mala comunicación en ruta e ineficiencias en los procesos de Check-in y Check-out debido a la recopilación manual de datos en planillas físicas, la pérdida de conectividad en zonas rurales o cordilleranas y la falta de validación geográfica en terreno.

**Solución:** Centralizar la agenda operativa en una app móvil Android con validación de geocerca GPS (150 m), persistencia local con sincronización automática al recuperar señal y trazabilidad en tiempo real hacia los sistemas de coordinación.

---

## Arquitectura del Sistema

La aplicación está construida bajo un enfoque **MVVM (Model - View - ViewModel)** con **Jetpack Compose** y estrategia **Offline-First**:

- **Capa de Presentación (UI):** Jetpack Compose + Material Design 3 (`LoginScreen`, `ServiciosScreen`, `DetalleScreen`, `DisponibilidadScreen`, `PerfilScreen`), con soporte bilingüe de la interfaz (`ES` / `EN`) y diseño adaptable al teclado.
- **Capa de Estado y Lógica (ViewModels):** `ServiciosViewModel` y `DetalleViewModel` gestionan los estados reactivos (`StateFlow`), validación de geocerca GPS mediante fórmula de Haversine (radio de 150 m) y ventana de anticipación operativa (15 minutos).
- **Capa de Persistencia Local (Offline-First):**
  - **Room Database:** Almacena registros de Check-in/Check-out, confirmaciones e incidencias con `idempotencyKey` único para evitar duplicados.
  - **`OfflineLinceCache`:** Guarda en caché local el catálogo y el detalle de servicios para operar sin conexión.
  - **WorkManager (`SyncOperacionesWorker`):** Sincroniza automáticamente en segundo plano las operaciones pendientes cuando el dispositivo recupera conexión a Internet.
- **Capa de Red (Retrofit 2 + OkHttp):** Comunicación híbrida con el microservicio backend propio en Spring Boot (Render), la API operativa de Southbound Travel y la API meteorológica de OpenWeatherMap.

---

## Documentación de APIs y Endpoints

### Enlaces Directos
- **URL Swagger UI (Backend Producción):** [Abrir Swagger UI — Proyecto Lince Backend](https://proyectolince-backend.onrender.com/swagger-ui/index.html#/)
- **API Operativa Southbound Travel:** `https://ws.southbound.travel/` *(VirtualHost local/staging sobre servidor WAMP — módulo `Lince` / `API`, respaldado con caché offline-first en la app)*
- **APK Release Firmada:** Disponible en la sección [**Releases**](../../releases) de este repositorio.

### Principales Endpoints Integrados
- **Backend Propio (`https://proyectolince-backend.onrender.com`):**
  - `POST /api/auth/login` — Autenticación de usuarios y asignación de rol (`Driver`, `Guía`, `Coordinador`).
  - `GET /api/servicios` — Consulta de servicios asignados y estado operativo sincronizado.
  - `POST /api/servicios/{id}/confirmar` — Confirmación o rechazo con motivo de reasignación.
  - `POST /api/operaciones/checkin` — Registro idempotente de Check-in con coordenadas GPS, precisión y validación de geocerca.
  - `POST /api/operaciones/checkout` — Registro idempotente de Check-out y cierre de servicio.
  - `POST /api/disponibilidad/bloqueos` — Gestión de bloqueos de agenda con validación de anticipación mínima.
- **API Southbound Travel (`https://ws.southbound.travel/`):**
  - Consumo del catálogo de transfers, servicios guiados y excursiones (`TRANSFER`, `GUIDED_SERVICE`, `EXCURSION`), itinerarios de origen/destino y pasajeros (`pax`).
- **API Meteorológica (`OpenWeatherMap`):**
  - `GET /data/2.5/weather` — Consulta de condiciones climáticas en tiempo real según coordenadas o destino de ruta.

---

## Roles y Funcionalidades Clave

1. **Driver (Conductor):**
   - Consulta su agenda diaria y futura de traslados (`TRANSFER`) y excursiones.
   - Acepta o rechaza servicios asignados (ingresando motivo de rechazo para reasignación).
   - Visualiza el vehículo asignado (patente, tipo e ID), origen, destino, agencia/grupo (`pax`) y código de reserva (`REF`).
   - Ejecuta **Check-in GPS** y **Check-out GPS** con validación de geocerca de 150 m y registro de observaciones en bitácora.
   - Abre rutas directamente en Google Maps / Waze desde la app.
2. **Guía de Turismo:**
   - Visualiza ficha enriquecida de excursiones y tours con fotografía referencial del destino, punto de encuentro (`Meeting Point`) y conductor asignado (`DRIVER ASSIGNED`).
   - Gestiona el **Checklist interactivo de pasajeros (`PAX CHECKLIST`)** marcando asistencia individual (`presentes / total`) antes de finalizar el tour.
   - Realiza Check-in grupal y cierre de tour con reporte automático de asistencia en las observaciones.
3. **Coordinador:**
   - Supervisa en tiempo real la operación completa (estado *Waiting Field Check-in*, *Active* y *Finished*).
   - Visualiza el personal asignado (`STAFF`: Driver y Guía con sus respectivos IDs), cliente y bitácora de horarios (`LOG`) en modo solo lectura.
   - Gestiona y supervisa la disponibilidad operativa y conflictos de agenda.

---

## Catálogo Completo de Funcionalidades de la Aplicación

### 1. Autenticación y Multi-Rol (`LoginScreen`)
- Inicio de sesión con validación de credenciales y selector rápido de rol operativo (**Driver**, **Guía**, **Coordinador**).
- Conmutador instantáneo de idioma de interfaz (**Español `ES`** / **Inglés `EN`**).
- Precarga silenciosa (*warm-up*) del servidor backend en Render desde el inicio para reducir tiempos de espera.
- Diseño responsivo con desplazamiento automático ante la apertura del teclado virtual.

### 2. Gestión y Filtrado de Agenda (`ServiciosScreen`)
- Listado dinámico de servicios sincronizados desde la API de Southbound Travel y el backend propio.
- Filtros combinables por fecha (**Hoy**, **Calendario / Todas las fechas**), tipo de servicio (**Todos**, **Transfer**, **Excursión**) y estado operativo (**Pendiente**, **Confirmado**, **En curso**, **Finalizado**, **Rechazado**).
- Tarjetas diferenciadas visualmente según tipo de servicio (ruta *Origen → Destino* para traslados y punto de encuentro con imagen para excursiones).
- Flujo de **Confirmación o Rechazo de servicio** con diálogo de motivo obligatorio al rechazar.
- Indicador visual permanente (**Banner Offline**) cuando el dispositivo trabaja sin conexión utilizando `OfflineLinceCache`.

### 3. Operación en Terreno y Trazabilidad GPS (`DetalleScreen`)
- **Validación de Geocerca (Geofence 150 m):** Cálculo en tiempo real de distancia mediante fórmula de Haversine entre la ubicación GPS actual del dispositivo y el punto de recogida, indicando estado *En zona* o *Fuera de radio* y botón de actualización manual de GPS.
- **Ciclo de Vida Operativo (`CONFIRMED` → `ACTIVE` → `FINISHED`):**
  - Registro de **Check-in GPS** con captura de coordenadas, precisión en metros y hora exacta.
  - Registro de **Check-out GPS** con campo de notas/observaciones en ruta y cierre del servicio.
  - Bitácora (`LOG`) visible durante y después del servicio con marcas de tiempo de Check-in, Check-out y observaciones.
- **Adaptación Inteligente según Tipo de Servicio:**
  - En **Transfers** y **Tours sin guía**, muestra el vehículo asignado (`VEHICLE ASSIGNED` con patente, tipo e ID) sin mostrar campos vacíos de guía.
  - En **Excursiones guiadas**, muestra el guía asignado, imagen del destino turístico y checklist de control de pasajeros (`PAX CHECKLIST`).
- **Clima en Ruta:** Consulta automática de temperatura y condición meteorológica del destino o ciudad de operación mediante OpenWeatherMap.
- **Navegación Externa:** Botón de acceso directo a **Waze / Google Maps** con geocodificación del destino o punto turístico.

### 4. Control de Disponibilidad y Bloqueos (`DisponibilidadScreen`)
- Calendario interactivo para que conductores y guías bloqueen días o rangos horarios no disponibles.
- Validación de reglas de negocio (anticipación mínima para solicitar bloqueos) y detección automática de conflictos con servicios ya asignados.
- Sincronización de bloqueos con el backend (`POST /api/disponibilidad/bloqueos`) y respaldo local.

### 5. Notificaciones y Perfil Operativo (`NotificacionesScreen` & `PerfilScreen`)
- Centro de alertas operativas sobre asignaciones, cambios de estado y sincronizaciones pendientes.
- Pantalla de perfil con identificación del usuario, rol activo, métricas/estado de sincronización offline y cierre de sesión seguro.

### 6. Arquitectura Offline-First y Sincronización Automática
- **Persistencia en Room Database:** Todas las acciones críticas (confirmaciones, check-in, check-out, observaciones y bloqueos) se guardan primero localmente en SQLite/Room.
- **Idempotencia:** Cada operación genera una clave única (`idempotencyKey`) que impide registros duplicados ante reintentos de red.
- **Cola de Sincronización con WorkManager (`SyncOperacionesWorker`):** Detecta automáticamente el retorno de conectividad a Internet y envía en segundo plano todas las operaciones pendientes al backend sin intervención del usuario.

### Recursos Nativos Integrados
- **GPS / Ubicación en tiempo real (`FusedLocationProviderClient`):** Lectura de latitud, longitud y margen de precisión para geocercas.
- **Llamadas telefónicas (`Intent.ACTION_DIAL`):** Marcación directa para contacto operativo.
- **Navegación GPS Externa (`Intent.ACTION_VIEW` con esquema `geo:`):** Apertura directa de apps de mapas instaladas.

---

## Identidad Visual y UI

- **Nombre de la App:** Southbound Field
- **Logotipo:** Configurado desde `R.drawable.logo_lince` y como icono nativo de la aplicación.
- **Paleta de Colores (Material Design 3):**
  - **Azul Principal (`AzulPrincipal`):** TopAppBar, botones primarios y pestañas activas.
  - **Verde Confirmado (`VerdeConfirmado` / `VerdeFondoBadge`):** Estados confirmados, llamadas y check-in exitoso.
  - **Gris & Fondo (`FondoPantalla` / `TextoGris` / `TextoOscuro`):** Contraste de alta legibilidad para uso en terreno bajo luz solar.

---

## Pasos de Instalación de la APK (Versión Release Firmada)

1. **Descargar la APK:**
   - Ingresa a la sección [**Releases**](../../releases) de este repositorio en GitHub y descarga el archivo **`app-release.apk`**.
2. **Preparar el dispositivo Android (Android 8.0 / API 26 o superior):**
   - Si tienes instalada una versión previa de desarrollo (*debug*), desinstálala antes para evitar conflictos de firma digital.
   - En el teléfono, ve a **Ajustes → Seguridad / Privacidad → Instalar aplicaciones desconocidas** y habilita el permiso para tu navegador o gestor de archivos.
3. **Instalar y verificar:**
   - Abre el archivo `app-release.apk` descargado y presiona **Instalar**.
   - Una vez instalada, puedes verificar su versión (`versionName` / `versionCode`) desde **Ajustes → Aplicaciones → Southbound Field** o en la pantalla de **Perfil** dentro de la app.

---

## Ejecución de Tests

### Pruebas Unitarias (JVM)
```bash
.\gradlew.bat testDebugUnitTest --tests "com.example.proyectolince.ExampleUnitTest"
