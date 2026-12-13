package sigbar.excepciones;

/** Se lanza cuando los datos o el estado actual no permiten realizar la operación. */
public class OperacionInvalidaException extends SigbarException {
    private static final long serialVersionUID = 1L;

    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
