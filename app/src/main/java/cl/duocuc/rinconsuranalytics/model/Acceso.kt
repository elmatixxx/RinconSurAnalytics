/**
 * ===================================================================================
 * CLASE MODEL: Acceso
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Representa una muestra de conteo registrada por el operador.
 * Reemplaza a la antigua AccessEntity de Room: ahora los datos viven en el backend
 * (Spring Boot + Supabase) y viajan como JSON a través de Retrofit.
 *
 * Gson convierte automáticamente este objeto <-> JSON usando los NOMBRES de las
 * propiedades, por eso coinciden 1:1 con la entidad Acceso del backend.
 * Los campos que el servidor genera (id, timestamp) son nulos al crear un registro.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.model

data class Acceso(
    val id: Long? = null,               // Lo asigna PostgreSQL al guardar
    val accesoId: Int,                  // 1, 2, 3 o 4
    val esIngreso: Boolean,             // true: Entrada / false: Salida
    val esComprador: Boolean,           // true: Compra / false: Tránsito
    val rangoEtario: String? = null,    // Joven (<25), Adulto (25-60), Senior (>60)
    val genero: String? = null,         // Hombre, Mujer, Otro
    val numeroAcompanantes: Int = 0,    // Cantidad de acompañantes
    val observaciones: String? = null,
    val timestamp: Long? = null,        // Fecha en milisegundos (si es null la pone el servidor)
    val usuarioId: Long? = null,        // Operador que registró la muestra
    val codigoCliente: String? = null   // UUID que evita duplicados si la muestra se reenvía
)
