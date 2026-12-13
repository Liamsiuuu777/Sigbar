package sigbar.excepciones;

/** Se lanza cuando las existencias no alcanzan para preparar lo solicitado. */
public class InventarioInsuficienteException extends SigbarException {
    private static final long serialVersionUID = 1L;

    public InventarioInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
