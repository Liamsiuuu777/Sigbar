package sigbar.modelo;

import java.io.Serializable;

/** Producto y cantidad que debe preparar una estación. */
public record LineaComanda(String productoId, int cantidad) implements Serializable {
}
