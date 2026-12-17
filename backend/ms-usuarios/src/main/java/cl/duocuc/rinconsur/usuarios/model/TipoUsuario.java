package cl.duocuc.rinconsur.usuarios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Tabla "tipo_usuarios": roles de la app (Administrador, Operador, Supervisor).
 */
@Entity
@Table(name = "tipo_usuarios")
public class TipoUsuario {

    @Id
    private Integer id;

    @NotBlank(message = "El tipo de usuario es obligatorio")
    @Size(max = 40, message = "El tipo de usuario no puede superar 40 caracteres")
    @Column(name = "tipo_usuario", nullable = false, unique = true, length = 40)
    private String tipoUsuario;

    public TipoUsuario() {}

    public TipoUsuario(Integer id, String tipoUsuario) {
        this.id = id;
        this.tipoUsuario = tipoUsuario;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }
}
