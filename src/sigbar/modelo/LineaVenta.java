package sigbar.modelo;

import java.io.Serializable;

/** Producto y cantidad incluidos en una venta ya cobrada. */
public record LineaVenta(String productoId, int cantidad) implements Serializable {
}
