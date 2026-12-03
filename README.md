# Rincón Sur Analytics

App Android de **conteo y segmentación de accesos** para Tienda Rincón Sur (Mall Plaza Norte).
Mide cuántas personas entran por cada uno de los 4 accesos, distingue **tránsito vs. compra** y presenta indicadores para apoyar decisiones comerciales.

Caso **DSY1105 – Desarrollo de Aplicaciones Móviles (DuocUC)** · Evaluación Parcial 4.

---

## 1. Nombre del proyecto

**Rincón Sur Analytics**: app móvil (Kotlin + Jetpack Compose) + microservicio Spring Boot + PostgreSQL (Supabase).

## 2. Integrante

Proyecto desarrollado de forma individual.

| Nombre | Rol | GitHub |
|---|---|---|
| Matías Flores | Desarrollo completo: app móvil, Retrofit, backend Spring Boot, base de datos, pruebas y APK firmado | [@elmatixxx](https://github.com/elmatixxx) |

## 3. Funcionalidades

- **Login y registro de operadores** validados contra el backend (`/api/usuarios`).
- **Acceso biométrico** (huella o rostro) con BiometricPrompt.
- **Registro de muestras** por acceso: entrada o salida, tránsito o compra, rango etario, género, acompañantes y observaciones.
- **Historial** con filtros (Todos, Tránsito, Compradores) y **CRUD completo**: crear, listar, editar y eliminar.
- **Dashboard** con flujo total, % tránsito, % conversión y estado por acceso, calculados en el backend.
- **Clima en Plaza Norte** (API externa Open-Meteo) con recomendación operativa según el clima.
- **Configuración API**: muestra la URL de Retrofit y prueba la conexión con el backend y la BD (`/api/health`).
- **Perfil y sesión** persistidos con DataStore.
- **CameraX** en el detalle de acceso.

**Arquitectura:** MVVM → `View (Compose)` → `ViewModel (StateFlow)` → `Repository (Result<T>)` → `Retrofit` → `Spring Boot` → `Supabase`.

## 4. Endpoints utilizados

### Microservicio propio (Spring Boot) — `http://10.0.2.2:8080/`

| Método | Endpoint | Uso en la app |
|---|---|---|
| POST | `/api/usuarios/login` | Iniciar sesión |
| POST | `/api/usuarios` | Crear cuenta |
| GET | `/api/accesos` | Historial |
| POST | `/api/accesos` | Guardar muestra |
| PUT | `/api/accesos/{id}` | Editar muestra |
| DELETE | `/api/accesos/{id}` | Eliminar muestra |
| GET | `/api/accesos/estadisticas` | Dashboard |
| GET | `/api/health` | Estado del backend y la BD |

Repositorio de la app: https://github.com/elmatixxx/RinconSurAnalytics
Repositorio del backend: https://github.com/elmatixxx/backend-rinconsur

### API externa — Open-Meteo `https://api.open-meteo.com/`

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/v1/forecast?latitude=-33.366&longitude=-70.678&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=America/Santiago` | Tarjeta "Clima en Plaza Norte" del Dashboard |

Se consume con **un cliente Retrofit separado** (`ClimaRetrofitClient`), por lo que no interfiere con el microservicio propio.

## 5. Pasos para ejecutar

1. **Backend:** abrir `backend-rinconsur` en IntelliJ y definir la variable de entorno `DB_PASSWORD` (contraseña de Supabase; `DB_URL` y `DB_USER` son opcionales y ya traen el Session pooler por defecto). Ejecutar `BackendApplication` o `mvnw spring-boot:run`. Verificar en `http://localhost:8080/api/health`.
2. **App:** abrir este proyecto en Android Studio y hacer Gradle Sync.
3. Ejecutar en un **emulador**. En un celular físico, cambiar `RINCONSUR_API_URL` en `gradle.properties` por `http://IP_DEL_PC:8080/`.
4. Iniciar sesión con **admin@rinconsur.cl / admin123**.
5. **Pruebas unitarias:** clic derecho en `app/src/test` → *Run Tests* (o *Run with Coverage* para ver el %), o por consola:
   ```bash
   ./gradlew testDebugUnitTest
   ```

### Pruebas unitarias (JUnit 4 + kotlinx-coroutines-test + MockWebServer)

| Archivo | Tests | Qué prueba |
|---|---|---|
| `AuthViewModelTest` | 7 | Login y registro: éxito, credenciales malas, validación local, sin conexión |
| `RegisterViewModelTest` | 9 | Formulario, guardar, editar, eliminar, estadísticas, health |
| `ClimaViewModelTest` | 3 | API externa: éxito, error, coordenadas por defecto |
| `RinconSurRepositoryImplTest` | 6 | Retrofit del backend contra MockWebServer (métodos, rutas, JSON, errores 400/401, servidor caído) |
| `ClimaRepositoryImplTest` | 3 | Retrofit de Open-Meteo (parámetros `@Query`, `@SerializedName`, errores) |
| `ValidacionesTest` | 8 | Reglas de validación de formularios |
| `CodigoClimaTest` | 6 | Traducción de códigos WMO de clima y recomendación operativa |
| **Total** | **42** | **42 aprobados, 0 fallidos** |

## Capturas (emulador Pixel, API 37, backend + Supabase en vivo)

| Login | Dashboard + clima | Registro de muestra |
|---|---|---|
| <img src="docs/capturas/01-login.png" width="220"> | <img src="docs/capturas/02-dashboard-clima.png" width="220"> | <img src="docs/capturas/03-registro.png" width="220"> |

| Historial (CRUD) | Confirmar eliminación | Perfil y sesión |
|---|---|---|
| <img src="docs/capturas/04-historial.png" width="220"> | <img src="docs/capturas/05-eliminar.png" width="220"> | <img src="docs/capturas/06-perfil.png" width="220"> |

## 6. APK firmado y llave `.jks`

- **APK firmado:** [`app/release/app-release.apk`](app/release/app-release.apk) (versión 1.0, ~15 MB)
- **Llave:** [`keystore/rinconsur.jks`](keystore/rinconsur.jks), alias `rinconsur`, RSA 2048, válida por 10.000 días
- **Configuración:** `app/build.gradle.kts` → `signingConfigs { create("release") }`. Las contraseñas se leen desde
  `keystore.properties`, que está en `.gitignore` y **no se sube** al repositorio.

Verificación de la firma (`apksigner verify --print-certs`):

```text
Verified using v2 scheme (APK Signature Scheme v2): true
Signer #1 certificate DN: CN=Rincon Sur Analytics, OU=DSY1105, O=DuocUC, L=Santiago, C=CL
Signer #1 certificate SHA-256 digest: f026e5063971eb60a4957dad9d12a37bfaf3fa4692bb8ff503c9d3bc0905cbf5
```

Para regenerarlo: crear `keystore.properties` en la raíz con `storeFile`, `storePassword`, `keyAlias` y `keyPassword`, y ejecutar `./gradlew assembleRelease`
(o en Android Studio: *Build → Generate Signed App Bundle / APK*).

APK de release instalado en el emulador, conectado al backend y a Open-Meteo:

<img src="docs/capturas/07-apk-release.png" width="220">

---

**Planificación:** _(enlace o captura del tablero Trello)_
