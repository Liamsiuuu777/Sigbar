package sigbar.modelo;

/** Estación donde se prepara un producto; define a dónde se envía la comanda. */
public enum Estacion {
    BARRA("Barra"),
    COCINA("Cocina");

    private final String etiqueta;

    Estacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
