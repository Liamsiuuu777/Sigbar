package sigbar.excepciones;

/** Se lanza cuando no se pueden guardar o leer los datos del archivo local. */
public class PersistenciaException extends SigbarException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
