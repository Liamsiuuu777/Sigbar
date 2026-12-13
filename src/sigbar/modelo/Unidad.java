package sigbar.modelo;

/** Unidades de medida de los insumos. */
public enum Unidad {
    ML("ml"),
    G("g"),
    UND("und");

    private final String simbolo;

    Unidad(String simbolo) {
        this.simbolo = simbolo;
    }

    public String simbolo() {
        return simbolo;
    }
}
