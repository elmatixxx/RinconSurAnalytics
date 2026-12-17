package cl.duocuc.rinconsur.accesos.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Tabla "conteo_accesos": cada muestra registrada por un operador en un acceso de la tienda.
 * Tiene los MISMOS nombres de campo que la clase Acceso de Android, así Retrofit (Gson)
 * convierte el JSON automáticamente en ambos sentidos.
 */
@Entity
@Table(name = "conteo_accesos")
public class Acceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Acceso físico de la tienda: 1, 2, 3 o 4. */
    @NotNull(message = "El acceso es obligatorio")
    @Min(value = 1, message = "El acceso debe estar entre 1 y 4")
    @Max(value = 4, message = "El acceso debe estar entre 1 y 4")
    @Column(name = "acceso_id", nullable = false)
    private Integer accesoId;

    /** true = Entrada / false = Salida. */
    @NotNull(message = "Debe indicar si es ingreso o salida")
    @Column(name = "es_ingreso", nullable = false)
    private Boolean esIngreso;

    /** true = Compra / false = Tránsito. */
    @NotNull(message = "Debe indicar si es comprador o tránsito")
    @Column(name = "es_comprador", nullable = false)
    private Boolean esComprador;

    /** Joven (<25), Adulto (25-60), Senior (>60). */
    @Size(max = 30)
    @Column(name = "rango_etario", length = 30)
    private String rangoEtario;

    /** Hombre, Mujer, Otro. */
    @Size(max = 20)
    @Column(length = 20)
    private String genero;

    @Max(value = 20, message = "Máximo 20 acompañantes por muestra")
    @Min(value = 0, message = "Los acompañantes no pueden ser negativos")
    @Column(name = "numero_acompanantes", nullable = false)
    private Integer numeroAcompanantes = 0;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
    @Column(length = 500)
    private String observaciones;

    /** Momento del registro en milisegundos. En el JSON se llama "timestamp" como en Android. */
    @JsonProperty("timestamp")
    @Column(name = "fecha_registro", nullable = false)
    private Long timestamp;

    /** Operador que registró la muestra (opcional). */
    @Column(name = "usuario_id")
    private Long usuarioId;

    /** UUID que genera la app. Si una muestra se reenvía por un corte de red, no se duplica. */
    @Size(max = 36)
    @Column(name = "codigo_cliente", length = 36, unique = true)
    private String codigoCliente;

    public Acceso() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getAccesoId() { return accesoId; }
    public void setAccesoId(Integer accesoId) { this.accesoId = accesoId; }

    public Boolean getEsIngreso() { return esIngreso; }
    public void setEsIngreso(Boolean esIngreso) { this.esIngreso = esIngreso; }

    public Boolean getEsComprador() { return esComprador; }
    public void setEsComprador(Boolean esComprador) { this.esComprador = esComprador; }

    public String getRangoEtario() { return rangoEtario; }
    public void setRangoEtario(String rangoEtario) { this.rangoEtario = rangoEtario; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public Integer getNumeroAcompanantes() { return numeroAcompanantes; }
    public void setNumeroAcompanantes(Integer numeroAcompanantes) { this.numeroAcompanantes = numeroAcompanantes; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getCodigoCliente() { return codigoCliente; }
    public void setCodigoCliente(String codigoCliente) { this.codigoCliente = codigoCliente; }
}
