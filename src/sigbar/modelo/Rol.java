package sigbar.modelo;

/** Roles de usuario definidos en el análisis del sistema (RF-01). */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    MESERO("Mesero"),
    CAJERO("Cajero");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
