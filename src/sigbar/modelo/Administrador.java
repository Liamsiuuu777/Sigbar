package sigbar.modelo;

import java.util.EnumSet;
import java.util.Set;

/** Usuario con acceso a todos los módulos; también puede cobrar. */
public class Administrador extends Usuario {
    private static final long serialVersionUID = 1L;

    public Administrador(String id, String nombre, String pin) {
        super(id, nombre, pin);
    }

    @Override
    public Rol rol() {
        return Rol.ADMINISTRADOR;
    }

    @Override
    public Set<Modulo> modulosPermitidos() {
        return EnumSet.allOf(Modulo.class);
    }

    @Override
    public boolean puedeCobrar() {
        return true;
    }
}
