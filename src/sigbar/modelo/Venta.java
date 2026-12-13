package sigbar.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/** Venta cobrada. Conserva el total y el costo calculados en el momento del cobro. */
public class Venta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final LocalDateTime fecha;
    private final String mesa;
    private final List<LineaVenta> lineas;
    private final long total;
    private final long costo;
    private final MedioPago medio;
    private final String usuario;
    private boolean cerrada;

    public Venta(int id, String mesa, List<LineaVenta> lineas, long total, long costo,
                 MedioPago medio, String usuario) {
        this.id = id;
        this.fecha = LocalDateTime.now();
        this.mesa = mesa;
        this.lineas = List.copyOf(lineas);
        this.total = total;
        this.costo = costo;
        this.medio = medio;
        this.usuario = usuario;
    }

    /** Marca la venta como incluida en un cierre de caja. */
    public void cerrar() {
        cerrada = true;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getMesa() {
        return mesa;
    }

    public List<LineaVenta> getLineas() {
        return lineas;
    }

    public long getTotal() {
        return total;
    }

    public long getCosto() {
        return costo;
    }

    public MedioPago getMedio() {
        return medio;
    }

    public String getUsuario() {
        return usuario;
    }

    public boolean isCerrada() {
        return cerrada;
    }
}
