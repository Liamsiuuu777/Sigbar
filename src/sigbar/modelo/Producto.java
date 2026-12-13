package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;
import java.util.List;

/** Producto del menú, con su precio, la estación que lo prepara y su receta. */
public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nombre;
    private final Estacion estacion;
    private final long precio;
    private final List<IngredienteReceta> receta;

    public Producto(String id, String nombre, Estacion estacion, long precio,
                    List<IngredienteReceta> receta) {
        if (precio <= 0) {
            throw new OperacionInvalidaException("El precio debe ser mayor que cero.");
        }
        if (receta == null || receta.isEmpty()) {
            throw new OperacionInvalidaException("El producto necesita al menos un insumo.");
        }
        this.id = id;
        this.nombre = nombre;
        this.estacion = estacion;
        this.precio = precio;
        this.receta = List.copyOf(receta);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public long getPrecio() {
        return precio;
    }

    public List<IngredienteReceta> getReceta() {
        return receta;
    }
}
