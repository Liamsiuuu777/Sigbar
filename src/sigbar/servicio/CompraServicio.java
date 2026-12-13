package sigbar.servicio;

import sigbar.excepciones.OperacionInvalidaException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.Insumo;
import sigbar.modelo.LineaOrden;
import sigbar.modelo.Modulo;
import sigbar.modelo.OrdenCompra;
import sigbar.modelo.Usuario;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Sugerencias de compra, órdenes por proveedor y recepción (RF-08 y RF-09). */
public class CompraServicio {
    private final BaseDatos bd;

    public CompraServicio(BaseDatos bd) {
        this.bd = bd;
    }

    /**
     * Calcula lo que conviene comprar: cada insumo bajo el mínimo se pide hasta el doble
     * del mínimo. No se vuelve a sugerir un insumo que ya está en una orden pendiente.
     */
    public List<SugerenciaCompra> sugerencias() {
        Set<String> yaPedidos = new HashSet<>();
        for (OrdenCompra orden : bd.ordenes()) {
            if (orden.getEstado() == OrdenCompra.Estado.PENDIENTE) {
                orden.getLineas().forEach(l -> yaPedidos.add(l.insumoId()));
            }
        }
        Map<String, List<LineaOrden>> porProveedor = new LinkedHashMap<>();
        for (Insumo insumo : bd.insumos()) {
            if (!insumo.bajoMinimo() || yaPedidos.contains(insumo.getId())) {
                continue;
            }
            double cantidad = Math.max(insumo.getMinimo() * 2 - insumo.getStock(),
                    insumo.getMinimo());
            long subtotal = Math.round(cantidad * insumo.getCostoUnitario());
            porProveedor.computeIfAbsent(insumo.getProveedorId(), k -> new ArrayList<>())
                    .add(new LineaOrden(insumo.getId(), cantidad, subtotal));
        }
        List<SugerenciaCompra> resultado = new ArrayList<>();
        porProveedor.forEach((proveedorId, lineas) -> {
            long total = lineas.stream().mapToLong(LineaOrden::subtotal).sum();
            resultado.add(new SugerenciaCompra(bd.proveedor(proveedorId), lineas, total));
        });
        return resultado;
    }

    /** Genera la orden de compra de un proveedor a partir de la sugerencia vigente. */
    public OrdenCompra generarOrden(Usuario actor, String proveedorId) {
        Permisos.exigir(actor, Modulo.COMPRAS);
        SugerenciaCompra sugerencia = sugerencias().stream()
                .filter(s -> s.proveedor().id().equals(proveedorId))
                .findFirst()
                .orElseThrow(() -> new OperacionInvalidaException(
                        "No hay insumos por pedir a ese proveedor."));
        OrdenCompra orden = new OrdenCompra(bd.siguienteOrden(), proveedorId,
                sugerencia.lineas());
        bd.agregarOrden(orden);
        return orden;
    }

    /** Recibe la orden: suma las cantidades al inventario y la marca como recibida. */
    public void recibirOrden(Usuario actor, int ordenId) {
        Permisos.exigir(actor, Modulo.COMPRAS);
        OrdenCompra orden = bd.orden(ordenId);
        orden.recibir();
        for (LineaOrden linea : orden.getLineas()) {
            bd.insumo(linea.insumoId()).ingresar(linea.cantidad());
        }
    }
}
