package sigbar.excepciones;

/** Se lanza cuando el usuario o el PIN son incorrectos, o el usuario está bloqueado. */
public class AutenticacionException extends SigbarException {
    private static final long serialVersionUID = 1L;

    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
