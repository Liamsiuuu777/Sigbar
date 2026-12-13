package sigbar.modelo;

import java.util.EnumSet;
import java.util.Set;

/** Usuario que cobra las cuentas y realiza el cierre de caja. */
public class Cajero extends Usuario {
    private static final long serialVersionUID = 1L;

    public Cajero(String id, String nombre, String pin) {
        super(id, nombre, pin);
    }

    @Override
    public Rol rol() {
        return Rol.CAJERO;
    }

    @Override
    public Set<Modulo> modulosPermitidos() {
        return EnumSet.of(Modulo.VENTAS, Modulo.CAJA);
    }

    @Override
    public boolean puedeCobrar() {
        return true;
    }
}
