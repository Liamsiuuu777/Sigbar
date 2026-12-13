package sigbar.modelo;

import java.util.EnumSet;
import java.util.Set;

/** Usuario que toma pedidos y envía comandas; no puede cobrar. */
public class Mesero extends Usuario {
    private static final long serialVersionUID = 1L;

    public Mesero(String id, String nombre, String pin) {
        super(id, nombre, pin);
    }

    @Override
    public Rol rol() {
        return Rol.MESERO;
    }

    @Override
    public Set<Modulo> modulosPermitidos() {
        return EnumSet.of(Modulo.VENTAS);
    }
}
