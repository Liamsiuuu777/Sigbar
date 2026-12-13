package sigbar.persistencia;

import sigbar.modelo.BaseDatos;

import java.util.Optional;

/**
 * Contrato de almacenamiento. La aplicación depende de esta interfaz y no de un
 * medio concreto, por lo que el archivo local se puede cambiar después por una
 * base de datos sin modificar la lógica de negocio.
 */
public interface Repositorio {

    /** Devuelve los datos guardados, o vacío si todavía no existen. */
    Optional<BaseDatos> cargar();

    void guardar(BaseDatos baseDatos);
}
