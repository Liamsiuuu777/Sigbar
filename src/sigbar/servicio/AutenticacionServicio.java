package sigbar.servicio;

import sigbar.excepciones.AutenticacionException;
import sigbar.excepciones.OperacionInvalidaException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.FabricaUsuarios;
import sigbar.modelo.Modulo;
import sigbar.modelo.Rol;
import sigbar.modelo.Usuario;

/** Inicio de sesión, registro de usuarios y desbloqueo (RF-01, RF-12 y RF-13). */
public class AutenticacionServicio {
    private final BaseDatos bd;

    public AutenticacionServicio(BaseDatos bd) {
        this.bd = bd;
    }

    /** Valida usuario y PIN. Tras tres fallos consecutivos el usuario se bloquea. */
    public Usuario ingresar(String idUsuario, String pin) {
        Usuario u = bd.buscarUsuario(idUsuario)
                .orElseThrow(() -> new AutenticacionException("El usuario no existe."));
        if (u.isBloqueado()) {
            throw new AutenticacionException("Usuario bloqueado por intentos fallidos. "
                    + "Solicite al administrador que lo desbloquee.");
        }
        if (!u.verificarPin(pin)) {
            u.registrarFallo();
            if (u.isBloqueado()) {
                throw new AutenticacionException("PIN incorrecto. El usuario quedó bloqueado.");
            }
            throw new AutenticacionException("PIN incorrecto. Intentos restantes: "
                    + (Usuario.MAX_INTENTOS - u.getIntentosFallidos()) + ".");
        }
        u.registrarAcierto();
        return u;
    }

    /** Crea un usuario nuevo. Solo lo puede hacer quien tenga acceso al módulo Usuarios. */
    public Usuario registrar(Usuario actor, String nombre, Rol rol, String pin) {
        Permisos.exigir(actor, Modulo.USUARIOS);
        if (nombre == null || nombre.isBlank()) {
            throw new OperacionInvalidaException("El nombre del usuario es obligatorio.");
        }
        boolean repetido = bd.usuarios().stream()
                .anyMatch(u -> u.getNombre().equalsIgnoreCase(nombre.trim()));
        if (repetido) {
            throw new OperacionInvalidaException("Ya existe un usuario con ese nombre.");
        }
        Usuario nuevo = FabricaUsuarios.crear(bd.siguienteIdUsuario(), nombre, rol, pin);
        bd.agregarUsuario(nuevo);
        return nuevo;
    }

    /** Quita el bloqueo de un usuario. Solo para quien administra usuarios. */
    public void desbloquear(Usuario actor, String idUsuario) {
        Permisos.exigir(actor, Modulo.USUARIOS);
        Usuario u = bd.buscarUsuario(idUsuario)
                .orElseThrow(() -> new OperacionInvalidaException("El usuario no existe."));
        u.desbloquear();
    }
}
