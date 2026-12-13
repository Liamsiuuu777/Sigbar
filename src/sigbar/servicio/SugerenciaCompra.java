package sigbar.servicio;

import sigbar.modelo.LineaOrden;
import sigbar.modelo.Proveedor;

import java.util.List;

/** Pedido sugerido a un proveedor con los insumos que están bajo el mínimo. */
public record SugerenciaCompra(Proveedor proveedor, List<LineaOrden> lineas, long total) {
}
