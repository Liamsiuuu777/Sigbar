package sigbar.modelo;

/** Módulos del sistema. El orden de declaración es el orden del menú. */
public enum Modulo {
    VENTAS("Ventas y comandas"),
    INVENTARIO("Inventario"),
    COMPRAS("Compras"),
    REPORTES("Reportes"),
    CAJA("Cierre de caja"),
    USUARIOS("Usuarios");

    private final String etiqueta;

    Modulo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
