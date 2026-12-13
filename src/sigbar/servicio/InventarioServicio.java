package sigbar.servicio;

import sigbar.excepciones.InventarioInsuficienteException;
import sigbar.excepciones.OperacionInvalidaException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.IngredienteReceta;
import sigbar.modelo.Insumo;
import sigbar.modelo.ItemPedido;
import sigbar.modelo.Merma;
import sigbar.modelo.Modulo;
import sigbar.modelo.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reglas de inventario: recetas, descuento, conteos y mermas (RF-05, RF-06 y RF-07). */
public class InventarioServicio {
    private final BaseDatos bd;

    public InventarioServicio(BaseDatos bd) {
        this.bd = bd;
    }

    /** Indica si las existencias alcanzan para preparar la cantidad pedida de un producto. */
    public boolean hayDisponibilidad(String productoId, int cantidad) {
        for (IngredienteReceta ing : bd.producto(productoId).getReceta()) {
            if (!bd.insumo(ing.insumoId()).hayExistencias(ing.cantidad() * cantidad)) {
                return false;
            }
        }
        return true;
    }

    /** Suma lo que consumen todos los ítems, agrupado por insumo. */
    public Map<String, Double> requerimiento(List<ItemPedido> items) {
        Map<String, Double> requerido = new LinkedHashMap<>();
        for (ItemPedido it : items) {
            for (IngredienteReceta ing : bd.producto(it.getProductoId()).getReceta()) {
                requerido.merge(ing.insumoId(), ing.cantidad() * it.getCantidad(), Double::sum);
            }
        }
        return requerido;
    }

    /**
     * Descuenta el inventario de todos los ítems o de ninguno. Primero verifica el
     * consumo acumulado por insumo (varios productos pueden compartir un insumo) y
     * solo después descuenta.
     */
    public void validarYDescontar(List<ItemPedido> items) {
        Map<String, Double> requerido = requerimiento(items);
        List<String> faltantes = new ArrayList<>();
        requerido.forEach((id, cantidad) -> {
            if (!bd.insumo(id).hayExistencias(cantidad)) {
                faltantes.add(bd.insumo(id).getNombre());
            }
        });
        if (!faltantes.isEmpty()) {
            throw new InventarioInsuficienteException(
                    "Inventario insuficiente de: " + String.join(", ", faltantes));
        }
        requerido.forEach((id, cantidad) -> bd.insumo(id).consumir(cantidad));
    }

    /** Costo de preparar una unidad del producto, según su receta. */
    public long costoProducto(String productoId) {
        double costo = 0;
        for (IngredienteReceta ing : bd.producto(productoId).getReceta()) {
            costo += bd.insumo(ing.insumoId()).getCostoUnitario() * ing.cantidad();
        }
        return Math.round(costo);
    }

    /** Registra un conteo físico: ajusta las existencias y deja constancia de la diferencia. */
    public void registrarConteo(Usuario actor, String insumoId, double contado) {
        Permisos.exigir(actor, Modulo.INVENTARIO);
        Insumo insumo = bd.insumo(insumoId);
        double diferencia = contado - insumo.getStock();
        insumo.fijarExistencias(contado);
        if (diferencia != 0) {
            double perdida = diferencia < 0 ? -diferencia : 0;
            String signo = diferencia > 0 ? "+" : "";
            bd.agregarMerma(new Merma(LocalDateTime.now(), insumoId, perdida,
                    "Ajuste por conteo físico (" + signo + (long) diferencia + ")",
                    actor.getNombre()));
        }
    }

    /** Registra una pérdida (derrame, cortesía, vencimiento) y descuenta las existencias. */
    public void registrarMerma(Usuario actor, String insumoId, double cantidad, String motivo) {
        Permisos.exigir(actor, Modulo.INVENTARIO);
        if (cantidad <= 0) {
            throw new OperacionInvalidaException("La cantidad debe ser mayor que cero.");
        }
        Insumo insumo = bd.insumo(insumoId);
        if (!insumo.hayExistencias(cantidad)) {
            throw new OperacionInvalidaException("La merma supera las existencias registradas.");
        }
        insumo.consumir(cantidad);
        bd.agregarMerma(new Merma(LocalDateTime.now(), insumoId, cantidad, motivo,
                actor.getNombre()));
    }

    /** Insumos con existencias iguales o inferiores al mínimo. */
    public List<Insumo> stockBajo() {
        return bd.insumos().stream().filter(Insumo::bajoMinimo).toList();
    }
}
