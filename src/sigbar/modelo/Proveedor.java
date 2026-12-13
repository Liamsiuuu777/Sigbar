package sigbar.modelo;

import java.io.Serializable;

/** Proveedor de insumos. */
public record Proveedor(String id, String nombre, String telefono) implements Serializable {
}
