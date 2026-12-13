package sigbar.excepciones;

/** Se lanza cuando el rol del usuario no permite ejecutar la operación solicitada. */
public class PermisoDenegadoException extends SigbarException {
    private static final long serialVersionUID = 1L;

    public PermisoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
