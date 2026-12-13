package sigbar.persistencia;

import sigbar.modelo.BaseDatos;

import java.util.Optional;

/** Implementación que no escribe en disco; se usa en pruebas y con la opción --memoria. */
public class RepositorioMemoria implements Repositorio {
    private BaseDatos guardada;

    @Override
    public Optional<BaseDatos> cargar() {
        return Optional.ofNullable(guardada);
    }

    @Override
    public void guardar(BaseDatos baseDatos) {
        this.guardada = baseDatos;
    }
}
