package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mesa (o la barra) con la cuenta abierta de sus pedidos. */
public class Mesa implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final List<ItemPedido> items = new ArrayList<>();

    public Mesa(String nombre) {
        this.nombre = nombre;
    }

    /** Agrega una unidad; si ya hay una línea pendiente del producto, la incrementa. */
    public void agregar(String productoId) {
        for (ItemPedido it : items) {
            if (!it.isEnviado() && it.getProductoId().equals(productoId)) {
                it.incrementar();
                return;
            }
        }
        items.add(new ItemPedido(productoId, 1));
    }

    /** Quita una línea que todavía no se ha enviado a barra o cocina. */
    public void quitar(int indice) {
        if (indice < 0 || indice >= items.size()) {
            throw new OperacionInvalidaException("Ese ítem no existe en la cuenta.");
        }
        if (items.get(indice).isEnviado()) {
            throw new OperacionInvalidaException("El ítem ya fue enviado y no se puede quitar.");
        }
        items.remove(indice);
    }

    public int cantidadPendiente(String productoId) {
        int total = 0;
        for (ItemPedido it : items) {
            if (!it.isEnviado() && it.getProductoId().equals(productoId)) {
                total += it.getCantidad();
            }
        }
        return total;
    }

    public List<ItemPedido> pendientes() {
        List<ItemPedido> lista = new ArrayList<>();
        for (ItemPedido it : items) {
            if (!it.isEnviado()) {
                lista.add(it);
            }
        }
        return lista;
    }

    public boolean hayPendientes() {
        return !pendientes().isEmpty();
    }

    public boolean estaOcupada() {
        return !items.isEmpty();
    }

    public int cantidadTotal() {
        return items.stream().mapToInt(ItemPedido::getCantidad).sum();
    }

    public void limpiar() {
        items.clear();
    }

    public String getNombre() {
        return nombre;
    }

    public List<ItemPedido> getItems() {
        return Collections.unmodifiableList(items);
    }
}
