package sigbar.servicio;

import sigbar.excepciones.PermisoDenegadoException;
import sigbar.modelo.Modulo;
import sigbar.modelo.Usuario;

/** Verificación centralizada de permisos por módulo. */
final class Permisos {

    private Permisos() {
    }

    /** Lanza PermisoDenegadoException si el usuario no puede usar el módulo. */
    static void exigir(Usuario usuario, Modulo modulo) {
        if (usuario == null) {
            throw new PermisoDenegadoException("Debe iniciar sesión.");
        }
        if (!usuario.puedeAcceder(modulo)) {
            throw new PermisoDenegadoException("El rol " + usuario.rol().etiqueta()
                    + " no tiene acceso al módulo " + modulo.etiqueta() + ".");
        }
    }
}
