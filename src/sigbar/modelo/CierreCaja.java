package sigbar.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Registro de un cierre de caja con el arqueo de efectivo. */
public record CierreCaja(LocalDateTime fecha, long total, long esperado, long contado,
                         long diferencia, String usuario) implements Serializable {
}
