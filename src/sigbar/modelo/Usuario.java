package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Set;

/**
 * Clase abstracta que representa a un usuario del sistema.
 *
 * Aplica abstracción y polimorfismo: cada rol (subclase) define qué módulos puede
 * usar y si puede cobrar. El PIN nunca se guarda en texto plano: se almacena su
 * derivación PBKDF2 con una sal aleatoria propia de cada usuario.
 */
public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int ITERACIONES = 65_536;

    /** Número de PIN incorrectos consecutivos que bloquean al usuario. */
    public static final int MAX_INTENTOS = 3;

    private final String id;
    private final String nombre;
    private final byte[] sal = new byte[16];
    private final byte[] hashPin;
    private int intentosFallidos;
    private boolean bloqueado;

    protected Usuario(String id, String nombre, String pin) {
        if (nombre == null || nombre.isBlank()) {
            throw new OperacionInvalidaException("El nombre del usuario es obligatorio.");
        }
        validarPin(pin);
        this.id = id;
        this.nombre = nombre.trim();
        new SecureRandom().nextBytes(sal);
        this.hashPin = derivar(sal, pin);
    }

    /** Verifica que el PIN tenga entre 4 y 8 dígitos. */
    public static void validarPin(String pin) {
        if (pin == null || !pin.matches("\\d{4,8}")) {
            throw new OperacionInvalidaException(
                    "El PIN debe tener entre 4 y 8 dígitos numéricos.");
        }
    }

    private static byte[] derivar(byte[] sal, String pin) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), sal, ITERACIONES, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo derivar el PIN", e);
        }
    }

    /** Compara el PIN ingresado con el almacenado, en tiempo constante. */
    public boolean verificarPin(String pin) {
        if (pin == null || pin.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(hashPin, derivar(sal, pin));
    }

    /** Rol del usuario; lo define cada subclase. */
    public abstract Rol rol();

    /** Módulos a los que el rol tiene acceso; lo define cada subclase. */
    public abstract Set<Modulo> modulosPermitidos();

    /** Por defecto un usuario no cobra; los roles autorizados lo sobrescriben. */
    public boolean puedeCobrar() {
        return false;
    }

    public boolean puedeAcceder(Modulo modulo) {
        return modulosPermitidos().contains(modulo);
    }

    public void registrarFallo() {
        intentosFallidos++;
        if (intentosFallidos >= MAX_INTENTOS) {
            bloqueado = true;
        }
    }

    public void registrarAcierto() {
        intentosFallidos = 0;
    }

    public void desbloquear() {
        bloqueado = false;
        intentosFallidos = 0;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    @Override
    public String toString() {
        return nombre + " (" + rol().etiqueta() + ")";
    }
}
