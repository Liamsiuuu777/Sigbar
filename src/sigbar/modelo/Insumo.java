package sigbar.modelo;

import sigbar.excepciones.InventarioInsuficienteException;
import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;

/**
 * Insumo o licor del inventario. Encapsula sus existencias: solo se pueden
 * modificar mediante los métodos que validan las reglas (consumir, ingresar,
 * fijar existencias).
 */
public class Insumo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nombre;
    private final Unidad unidad;
    private double stock;
    private final double minimo;
    private final long costoUnitario;
    private final String proveedorId;

    public Insumo(String id, String nombre, Unidad unidad, double stock, double minimo,
                  long costoUnitario, String proveedorId) {
        if (stock < 0 || minimo < 0 || costoUnitario < 0) {
            throw new OperacionInvalidaException("Los valores del insumo no pueden ser negativos.");
        }
        this.id = id;
        this.nombre = nombre;
        this.unidad = unidad;
        this.stock = stock;
        this.minimo = minimo;
        this.costoUnitario = costoUnitario;
        this.proveedorId = proveedorId;
    }

    public boolean hayExistencias(double cantidad) {
        return stock >= cantidad;
    }

    /** Descuenta existencias; falla si no alcanzan. */
    public void consumir(double cantidad) {
        if (cantidad <= 0) {
            throw new OperacionInvalidaException("La cantidad debe ser mayor que cero.");
        }
        if (!hayExistencias(cantidad)) {
            throw new InventarioInsuficienteException("Inventario insuficiente de " + nombre);
        }
        stock -= cantidad;
    }

    /** Suma existencias (por ejemplo, al recibir una orden de compra). */
    public void ingresar(double cantidad) {
        if (cantidad <= 0) {
            throw new OperacionInvalidaException("La cantidad debe ser mayor que cero.");
        }
        stock += cantidad;
    }

    /** Fija las existencias al valor contado físicamente. */
    public void fijarExistencias(double nuevo) {
        if (nuevo < 0) {
            throw new OperacionInvalidaException("El conteo no puede ser negativo.");
        }
        stock = nuevo;
    }

    public boolean bajoMinimo() {
        return stock <= minimo;
    }

    public boolean agotado() {
        return stock <= 0;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Unidad getUnidad() {
        return unidad;
    }

    public double getStock() {
        return stock;
    }

    public double getMinimo() {
        return minimo;
    }

    public long getCostoUnitario() {
        return costoUnitario;
    }

    public String getProveedorId() {
        return proveedorId;
    }
}
