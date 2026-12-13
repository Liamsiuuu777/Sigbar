package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;

/** Línea de una cuenta: un producto, su cantidad y si ya fue enviado a barra o cocina. */
public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String productoId;
    private int cantidad;
    private boolean enviado;

    public ItemPedido(String productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new OperacionInvalidaException("La cantidad debe ser mayor que cero.");
        }
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    public void incrementar() {
        cantidad++;
    }

    public void marcarEnviado() {
        enviado = true;
    }

    public String getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public boolean isEnviado() {
        return enviado;
    }
}
