package sigbar.excepciones;

/**
 * Excepción base del sistema. Toda regla de negocio violada se reporta con una
 * subclase de esta excepción, de modo que la interfaz pueda mostrar un mensaje
 * claro sin interrumpir la ejecución.
 */
public class SigbarException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SigbarException(String mensaje) {
        super(mensaje);
    }
}
