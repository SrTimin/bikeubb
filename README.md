# BikeUBB

> **Prueba los flujos interactivos sin instalar Android:**
> - **Réplica web interactiva:** [https://bikeubb-demo.vercel.app/](https://bikeubb-demo.vercel.app/)
> - **Portafolio del autor:** [https://portfolio-matias-bravo.vercel.app/](https://portfolio-matias-bravo.vercel.app/)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.03-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material 3](https://img.shields.io/badge/Material%203-UI-00529B)](https://m3.material.io/)
[![Room](https://img.shields.io/badge/Room-2.6.1-3DDC84?logo=android&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Min SDK](https://img.shields.io/badge/Android-Min%20SDK%2024%20%7C%20Target%2034-34A853?logo=android&logoColor=white)](https://developer.android.com/)

Aplicación nativa Android para la **gestión, trazabilidad y seguridad de estacionamientos de bicicletas y scooters eléctricos** en el Campus Concepción de la Universidad del Bío-Bío (Av. Collao 1202).

---

## Problema que resuelve

En campus universitarios con alta circulación de bicicletas y scooters eléctricos, el control manual de bicicleteros suele presentar tres brechas:

1. **Baja trazabilidad de propiedad y permanencia:** dificulta verificar rápidamente a quién pertenece un vehículo estacionado al momento de un retiro o inspección.
2. **Desconocimiento de disponibilidad:** los estudiantes recorren distintos sectores sin saber qué bicicleteros tienen cupos libres, techo, cámaras o guardia asignado.
3. **Respuesta lenta ante incidencias de seguridad:** no existe un canal directo para alertar al guardia más cercano cuando ocurre un problema en un bicicletero específico.

**BikeUBB** resuelve estos puntos integrando check-in/check-out por código QR, un plano interactivo de ocupación en tiempo real, verificación instantánea para guardias y un sistema de alarma con despacho por proximidad al guardia de turno más cercano.

---

## Funcionalidades principales

### Acceso y modos de prueba
- Inicio de sesión por **RUT** (normalización automática de puntos y guiones) o **correo institucional/personal**, además de registro local de nuevos estudiantes.
- **Accesos rápidos Demo (Estudiante y Guardia)** y cambio directo de rol desde la barra superior para evaluar ambos flujos sin fricción.
- Si existe una alarma activa, el acceso a modo Guardia abre automáticamente el turno del guardia más cercano asignado a dicha alerta.

### Rol Estudiante
- **Inicio y Credencial Digital UBB:** credencial institucional (nombre, carrera, RUT, año de ingreso, sede), tarjeta de estacionamiento activo con **cronómetro en vivo (`HH:MM:SS`)**, confirmación de salida, métricas rápidas y edición de datos de contacto.
- **Mapa esquemático del campus y bicicleteros:** plano interactivo dibujado con Compose `Canvas` que cubre **5 bicicleteros reales** (*Edificio Gantes*, *Facultad de Ingeniería*, *Biblioteca Central*, *Gimnasio y Deportes*, *FACE y Aulas AA*; **80 puestos totales**, `#1` al `#80`). Incluye filtros (*Con techo*, *Con guardia*, *Con cámaras*), indicadores de ocupación y *bottom sheet* con la grilla de puestos (libre, ocupado o propio) para iniciar el flujo de escaneo directamente.
- **Control QR (check-in / check-out):** escaneo con cámara en orientación vertical (ZXing) para códigos `UBB-BICI-Estacionamiento:<1..80>` (o formato compacto `#N`). Valida puestos ocupados por terceros, registros activos previos y vehículos faltantes. Incluye **selector de bicicletero, ingreso manual y generador de código QR en pantalla** para pruebas en emulador o sin cámara.
- **Gestión de vehículos:** CRUD completo de bicicletas y scooters eléctricos (tipo, marca, modelo, color con muestra visual, número de serie/marco, notas de candado/señas particulares, selección de vehículo principal y bloqueo de eliminación mientras está estacionado).
- **Historial y estadísticas:** filtros (*Todos*, *Activos*, *Completados*), contador de viajes, tiempo acumulado, estimación de **CO₂ ahorrado** (~1,35 kg por viaje) y bicicletero más frecuente, diferenciando retiros propios de retiros validados por guardia.

### Rol Guardia
- **Panel de control del campus:** selector de guardia en turno (3 guardias distribuidos en zonas del campus con indicador de alertas asignadas), métricas en vivo (vehículos estacionados, % de ocupación, alertas abiertas), buscador instantáneo por estudiante, RUT, vehículo, color, bicicletero o puesto, y validación de retiro con observación.
- **Verificación QR:** escaneo con cámara, chips de acceso rápido a puestos actualmente ocupados o consulta manual para inspeccionar propietario, carrera, RUT, teléfono, correo y detalles del vehículo (color, serie, notas), con validación directa de retiro.
- **Gestión de incidencias:** registro de novedades asociadas a bicicletero/puesto con categorías rápidas (*Candado mal asegurado*, *Fuera de horario*, *Daño en bicicletero*, *Seguridad*), niveles de severidad (`BAJA`, `MEDIA`, `ALTA`), filtros (*Abiertas*, *Resueltas*, *Todas*) y cambio de estado resolver/reabrir.

### Sistema de alarma y despacho por proximidad
- Desde Inicio o desde el detalle de cualquier bicicletero en el mapa, el estudiante puede activar **"Llamar a un guardia"** eligiendo bicicletero, motivo (*Asistencia en bicicletero*, *Candado atascado*, *Situación sospechosa*, *Problema con QR / retiro*) y nota adicional.
- El repositorio calcula la distancia euclidiana aproximada en metros entre el bicicletero seleccionado y las coordenadas de cada guardia en turno, asignando automáticamente al **guardia más cercano**.
- En la vista del guardia asignado se dispara un diálogo de alerta con animación pulsante y **retroalimentación sonora (`ToneGenerator`) + vibración (`Vibrator` / `VibratorManager`)** cada 2,4 segundos hasta que se silencia o se confirma con **"Acudir ahora"**, sincronizando el ciclo completo de estados (`PENDING` -> `EN_ROUTE` -> `RESOLVED` / `CANCELLED`).

---

## Stack técnico y arquitectura

| Capa / Área | Tecnología verificada en el repositorio |
| :--- | :--- |
| **Lenguaje y toolchain** | Kotlin `2.0.21`, Java `17`, Gradle `8.6`, AGP `8.4.0`, KSP `2.0.21-1.0.27`, Version Catalog (`libs.versions.toml`) |
| **UI** | Jetpack Compose (BOM `2024.09.03`), Material 3, Material Icons Extended, Edge-to-Edge, Compose `Canvas` (mapa esquemático) |
| **Arquitectura** | MVVM + Repository Pattern, Unidirectional Data Flow (UDF), inyección manual en `BikeUbbApplication` y `ViewModelProvider.Factory` |
| **Asincronía y estado** | Kotlin Coroutines `1.9.0`, `StateFlow`, `SharedFlow`, operadores reactivos (`combine`, `flatMapLatest`), `collectAsStateWithLifecycle` |
| **Persistencia local** | Room `2.6.1` (`bike_ubb_v2.db`, offline-first con 6 entidades) + `SharedPreferences` reactivo para sesión (`SessionPreferences`) |
| **Escaneo y generación QR** | ZXing Android Embedded `4.3.0` (`ScanContract`, `CaptureActivityPortrait`, `BarcodeEncoder`) |
| **Alertas nativas** | `ToneGenerator` (`STREAM_ALARM`) + `Vibrator` / `VibratorManager` (`AlarmFeedbackHelper`) |
| **Compatibilidad Android** | `minSdk 24` (Android 7.0) · `targetSdk 34` · `compileSdk 34` |

### Arquitectura y flujo de datos

```text
UI (Jetpack Compose + Material 3)
  └── observa StateFlow / SharedFlow (collectAsStateWithLifecycle)
        ▼
BikeUbbViewModel
  └── expone estado reactivo y despacha acciones de usuario
        ▼
BikeUbbRepository
  └── lógica de negocio (validación QR, métricas, despacho al guardia más cercano)
        ▼
Capa Local (Offline-First)
  ├── Room (BikeUbbDatabase / BikeUbbDao) -> 6 tablas SQLite + SeedData inicial
  └── SessionPreferences (SharedPreferences -> StateFlow<Long?>)
```

### Modelo de datos local (Room)
Base de datos `bike_ubb_v2.db` con siembra inicial concurrent-safe (`Mutex` en `BikeUbbDatabase.ensureSeeded`) para probar todos los flujos sin configurar un servidor externo:

- `users`: estudiantes y guardias (datos académicos/contacto, rol y coordenadas de zona para guardias).
- `vehicles`: bicicletas y scooters registrados por usuario.
- `bike_racks`: 5 bicicleteros del campus con capacidad, rango de puestos, equipamiento y posición en el mapa.
- `parking_records`: historial y registros activos de check-in/check-out (`ACTIVE`, `COMPLETED`, `GUARD_RELEASED`).
- `incidents`: incidencias reportadas por guardias con severidad y estado de resolución.
- `guard_alerts`: llamados de asistencia despachados al guardia más cercano con seguimiento de estado.

### Estructura del proyecto

```text
app/src/main/java/com/example/ubbbicicletas/
├── BikeUbbApplication.kt           # Contenedor manual de dependencias (DB, Prefs, Repository)
├── MainActivity.kt                 # Entry point Edge-to-Edge + ViewModel factory
├── CaptureActivityPortrait.kt      # Actividad ZXing bloqueada en orientación vertical
├── data/
│   ├── local/
│   │   ├── Entities.kt             # Entidades Room y enums de dominio
│   │   ├── BikeUbbDao.kt           # Consultas reactivas (Flow) y operaciones CRUD
│   │   ├── BikeUbbDatabase.kt      # Configuración Room v2 y seed inicial
│   │   ├── SeedData.kt             # Datos iniciales realistas del Campus Concepción
│   │   └── SessionPreferences.kt   # Persistencia reactiva de sesión activa
│   └── repository/
│       └── BikeUbbRepository.kt    # Reglas de negocio, parser QR y cálculo de proximidad
└── ui/
    ├── BikeUbbApp.kt               # Enrutamiento por rol (Login, StudentShell, GuardShell)
    ├── viewmodel/
    │   └── BikeUbbViewModel.kt     # Estado UI reactivo y eventos (Snackbar / QR / Alertas)
    ├── screens/
    │   ├── LoginScreen.kt          # Login UBB, registro y accesos demo
    │   ├── StudentHomeScreen.kt    # Credencial, cronómetro activo y acceso a guardia
    │   ├── CampusRacksScreen.kt    # Plano Canvas del campus, filtros y grilla de puestos
    │   ├── QrScannerScreen.kt      # Escáner ZXing + simulador/generador QR sin cámara
    │   ├── VehiclesScreen.kt       # CRUD de bicicletas y scooters
    │   ├── HistoryScreen.kt        # Historial filtrable y métricas de uso / CO₂
    │   └── GuardScreens.kt         # Dashboard de control, verificación QR e incidencias
    ├── components/
    │   ├── UbbBottomBar.kt         # Barra inferior curva institucional con botón central
    │   ├── UbbComponents.kt        # TopBar, tarjetas, etiquetas de estado y muestras de color
    │   └── GuardAlertComponents.kt # Diálogos y tarjetas de alarma y despacho de guardia
    ├── theme/                      # Paleta institucional UBB, tipografía y tema Material 3
    └── util/
        ├── AlarmFeedbackHelper.kt  # Alarma sonora y vibración en dispositivo del guardia
        └── Formatters.kt           # Formateo de fechas/duraciones y generación de bitmaps QR
```

---

## Compilación y ejecución local

### Requisitos
- **Android Studio** (Iguana o superior recomendado) con **Android SDK 34** instalado.
- **JDK 17** configurado como Gradle JDK.
- Dispositivo físico Android (API 24+) o emulador Android.
- *No requiere backend, claves de API ni configuración externa:* la app opera 100% offline con datos iniciales precargados en Room.

### Pasos en Android Studio
1. Clona el repositorio:
   ```bash
   git clone https://github.com/SrTimin/bikeubb.git
   cd bikeubb
   ```
2. Abre la carpeta del proyecto en **Android Studio** y espera a que finalice la sincronización de Gradle.
3. Selecciona un emulador o dispositivo conectado y presiona **Run (`app`)**.

### Compilación por línea de comandos (opcional)
```bash
# Windows (PowerShell / CMD)
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```
El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

### Guía rápida para probar los flujos
- **Acceso inmediato:** en la pantalla de login, usa los accesos directos **Demo: Estudiante** o **Demo: Guardia** (o inicia sesión con `20.458.912-3` / `matias.gonzalez@alumnos.ubiobio.cl` y cualquier contraseña en modo local).
- **Probar QR sin cámara:** en la pestaña **Escanear QR**, selecciona un bicicletero y presiona **Validar código** (también puedes tocar cualquier puesto en el mapa del campus).
- **Probar alarma por proximidad:** desde **Estudiante**, pulsa **Llamar a un guardia**, elige un bicicletero y envía la alarma; luego cambia a la vista **Guardia** desde el ícono de escudo en la barra superior para ver la alerta asignada al guardia más cercano con sonido y vibración.

---

## Autor

Desarrollado por **Matías Bravo** · [Portafolio](https://portfolio-matias-bravo.vercel.app/) · [Demo Web Interactiva](https://bikeubb-demo.vercel.app/)
