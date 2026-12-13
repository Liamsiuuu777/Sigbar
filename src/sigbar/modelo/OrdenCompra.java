package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/** Orden de compra dirigida a un proveedor. */
public class OrdenCompra implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Estados posibles de la orden. */
    public enum Estado { PENDIENTE, RECIBIDA }

    private final int id;
    private final String proveedorId;
    private final List<LineaOrden> lineas;
    private final long total;
    private final LocalDateTime fecha;
    private Estado estado = Estado.PENDIENTE;

    public OrdenCompra(int id, String proveedorId, List<LineaOrden> lineas) {
        this.id = id;
        this.proveedorId = proveedorId;
        this.lineas = List.copyOf(lineas);
        this.total = lineas.stream().mapToLong(LineaOrden::subtotal).sum();
        this.fecha = LocalDateTime.now();
    }

    /** Cambia el estado a recibida; una orden solo se puede recibir una vez. */
    public void recibir() {
        if (estado == Estado.RECIBIDA) {
            throw new OperacionInvalidaException("La orden " + id + " ya fue recibida.");
        }
        estado = Estado.RECIBIDA;
    }

    public int getId() {
        return id;
    }

    public String getProveedorId() {
        return proveedorId;
    }

    public List<LineaOrden> getLineas() {
        return lineas;
    }

    public long getTotal() {
        return total;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Estado getEstado() {
        return estado;
    }
}
