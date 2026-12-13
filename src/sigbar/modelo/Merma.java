package sigbar.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Pérdida o ajuste de inventario. Si el ajuste es un sobrante, la cantidad
 * perdida es cero y el detalle queda en el motivo.
 */
public record Merma(LocalDateTime fecha, String insumoId, double cantidad, String motivo,
                    String usuario) implements Serializable {
}
