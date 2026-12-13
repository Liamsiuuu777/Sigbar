package sigbar.modelo;

import java.io.Serializable;

/** Cantidad de un insumo que consume una unidad de producto (una línea de la receta). */
public record IngredienteReceta(String insumoId, double cantidad) implements Serializable {
}
