package sigbar.modelo;

import java.io.Serializable;

/** Insumo, cantidad y subtotal solicitados en una orden de compra. */
public record LineaOrden(String insumoId, double cantidad, long subtotal)
        implements Serializable {
}
