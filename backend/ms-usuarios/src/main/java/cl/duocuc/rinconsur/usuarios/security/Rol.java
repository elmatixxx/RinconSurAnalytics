package cl.duocuc.rinconsur.usuarios.security;

/** Roles del sistema. El id coincide con la tabla tipo_usuarios. */
public enum Rol {
    ADMINISTRADOR(1, "Administrador"),
    OPERADOR(2, "Operador Conteo y Muestreo"),
    SUPERVISOR(3, "Supervisor"),
    ANALISTA(4, "Analista Comercial");

    private final int id;
    private final String nombre;

    Rol(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }

    public static Rol desdeId(int id) {
        for (Rol rol : values()) {
            if (rol.id == id) return rol;
        }
        throw new IllegalArgumentException("Rol desconocido: " + id);
    }
}
