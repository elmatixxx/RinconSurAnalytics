# Rincón Sur Analytics

App Android de **conteo y segmentación de accesos** para Tienda Rincón Sur (Mall Plaza Norte). Registra quién pasa por cada uno de los 4 accesos, separa **tránsito de compra** y entrega indicadores para decisiones comerciales.

DSY1105 Desarrollo de Aplicaciones Móviles, DuocUC. Evaluación Final Transversal.

## 1. Integrante

| Nombre | GitHub |
|---|---|
| Matías Flores (proyecto individual) | [@elmatixxx](https://github.com/elmatixxx) |

Historial de trabajo: [commits del repositorio](https://github.com/elmatixxx/RinconSurAnalytics/commits/main).

## 2. Funcionalidades

- Login, registro, recuperación de contraseña con código de 6 dígitos y edición de perfil.
- Cuatro roles con privilegios distintos (ver tabla).
- CRUD de muestras con reglas de negocio validadas en el backend.
- Registro sin conexión: la muestra queda en el teléfono y se envía después, sin duplicarse.
- Panel con flujo, conversión y estado por acceso; analítica por hora y rango etario.
- Gestión de usuarios para el administrador.
- Clima de Plaza Norte con recomendación operativa (API externa).
- Recursos nativos: **cámara** (fotos privadas de cada acceso, con permiso en uso) y **biometría** (huella o rostro para abrir la sesión guardada).

### Roles

| | Analista | Operador | Supervisor | Administrador |
|---|:-:|:-:|:-:|:-:|
| Ver panel, historial y analítica | ✔ | ✔ | ✔ | ✔ |
| Registrar muestras | | ✔ | ✔ | ✔ |
| Editar muestras | | propias, 24 h | todas | todas |
| Eliminar muestras | | | ✔ | ✔ |
| Gestionar usuarios | | | | ✔ |

Los permisos se revisan en el backend; la app solo oculta lo que el rol no puede usar.

## 3. Arquitectura

```text
Compose (view) → ViewModel (StateFlow) → Repository → Retrofit → ms-usuarios :8081 ─┐
                                              │                 → ms-accesos  :8080 ─┴→ PostgreSQL (Supabase) o H2
                                              └→ Room / DataStore (teléfono)
```

- `app/`: aplicación Kotlin + Jetpack Compose, MVVM.
- `backend/ms-usuarios`: cuentas, roles, sesión y recuperación.
- `backend/ms-accesos`: muestras, estadísticas y analítica.
- **Herencia y polimorfismo:** `Rol` es una clase sellada; cada subclase define `puedeEditar`, `puedeRegistrar`, `puedeEliminar` y `puedeGestionarUsuarios`. También heredan de una base común los repositorios (`BaseRepository`) y los ViewModel (`BaseViewModel`).

| Dato | Dónde | Por qué |
|---|---|---|
| Usuarios y muestras | Base de datos del backend | Se comparten entre teléfonos |
| Muestras sin enviar | Room | No se pierden si no hay conexión |
| Fotos de los accesos | Archivos privados + Room | Son respaldo del equipo que las tomó |
| Sesión | DataStore | Permite volver a entrar con huella |

## 4. Endpoints

Salvo los públicos, todos piden `Authorization: Bearer <token>`.

### ms-usuarios (`http://10.0.2.2:8081/`)

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/usuarios/login` | Público |
| POST | `/api/usuarios` | Público (registro) |
| POST | `/api/usuarios/recuperar` y `/restablecer` | Público |
| GET, PUT | `/api/usuarios/me` | Con sesión |
| GET, POST | `/api/admin/usuarios` | Administrador |
| PUT, DELETE | `/api/admin/usuarios/{id}` | Administrador |
| GET | `/api/health` | Público |

### ms-accesos (`http://10.0.2.2:8080/`)

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/accesos`, `/api/accesos/{id}` | Con sesión |
| POST | `/api/accesos` | Operador, supervisor, administrador |
| PUT | `/api/accesos/{id}` | Según rol |
| DELETE | `/api/accesos/{id}` | Supervisor, administrador |
| GET | `/api/accesos/estadisticas` | Con sesión |
| GET | `/api/accesos/analitica?dias=7&accesoId=1` | Con sesión |
| GET | `/api/health` | Público |

### API externa: Open-Meteo (`https://api.open-meteo.com/`)

`GET /v1/forecast` con las coordenadas de Plaza Norte, para la tarjeta de clima del inicio.

## 5. Cómo ejecutar

Requisitos: JDK 21 y Android Studio.

1. **Backend local** (base H2, sin internet): ejecutar `backend/iniciar-local.bat`. Comprobar `http://localhost:8080/api/health` y `http://localhost:8081/api/health`.
2. **App:** abrir la carpeta en Android Studio, sincronizar Gradle y ejecutar en un emulador.
3. **Celular físico:** cambiar `RINCONSUR_ACCESOS_URL` y `RINCONSUR_USUARIOS_URL` en `gradle.properties` por `http://IP_DEL_PC:8080/` y `:8081/`, en la misma red wifi, y volver a compilar.

| Cuenta de prueba | Contraseña |
|---|---|
| admin@rinconsur.cl | admin123 |
| supervisor@rinconsur.cl | supervisor123 |
| operador@rinconsur.cl | operador123 |
| analista@rinconsur.cl | analista123 |

**Con Supabase:** definir estas variables y ejecutar `mvnw spring-boot:run` en cada microservicio.

| Variable | Obligatoria | Uso |
|---|---|---|
| `DB_PASSWORD` | Sí | Contraseña de la base |
| `TOKEN_SECRET` | Sí | Mínimo 16 caracteres, igual en ambos servicios |
| `DB_URL`, `DB_USER` | No | Otra base de datos |
| `MAIL_USER`, `MAIL_PASSWORD` | No | Enviar el código de recuperación por correo. Sin ellas, aparece en la consola de ms-usuarios |

## 6. Pruebas

| Módulo | Pruebas | Comando |
|---|---|---|
| App | 76 | `./gradlew testDebugUnitTest koverLogDebug` |
| ms-usuarios | 15 | `mvnw test` |
| ms-accesos | 23 | `mvnw test` |

Cobertura de la lógica de la app (modelos, validaciones, repositorios y ViewModel): **97,8 %** de líneas. Las pantallas Compose quedan fuera de la medición. `./gradlew koverVerifyDebug` falla si baja de 80 %, y `koverHtmlReportDebug` genera el informe.

## 7. APK firmado y llave

- APK: [`app/release/app-release.apk`](app/release/app-release.apk), versión 2.0.
- Llave: [`keystore/rinconsur.jks`](keystore/rinconsur.jks), alias `rinconsur`.
- La firma se configura en `app/build.gradle.kts` y lee las contraseñas de `keystore.properties`, que no se sube al repositorio. Para compilarlo en otro equipo, copiar `keystore.properties.example`, completar las claves y ejecutar `./gradlew assembleRelease`.

## 8. Capturas

| Validación | Inicio | Registro | Historial |
|---|---|---|---|
| <img src="docs/capturas/01-login.png" width="180"> | <img src="docs/capturas/02-dashboard-clima.png" width="180"> | <img src="docs/capturas/03-registro.png" width="180"> | <img src="docs/capturas/04-historial.png" width="180"> |

| Eliminar | Perfil | Servicios | Usuarios |
|---|---|---|---|
| <img src="docs/capturas/05-eliminar.png" width="180"> | <img src="docs/capturas/06-perfil.png" width="180"> | <img src="docs/capturas/07-apk-release.png" width="180"> | <img src="docs/capturas/08-usuarios.png" width="180"> |

| Detalle de acceso | Analítica |
|---|---|
| <img src="docs/capturas/09-detalle-acceso.png" width="180"> | <img src="docs/capturas/10-analitica.png" width="180"> |
