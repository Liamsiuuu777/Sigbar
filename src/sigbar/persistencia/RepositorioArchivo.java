package sigbar.persistencia;

import sigbar.excepciones.PersistenciaException;
import sigbar.modelo.BaseDatos;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Guarda y lee los datos en un archivo local mediante serialización de Java. */
public class RepositorioArchivo implements Repositorio {
    private final Path archivo;

    public RepositorioArchivo(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public Optional<BaseDatos> cargar() {
        if (!Files.exists(archivo)) {
            return Optional.empty();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(archivo))) {
            return Optional.of((BaseDatos) in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("No se pudo leer " + archivo + ": " + e.getMessage());
        }
    }

    @Override
    public void guardar(BaseDatos baseDatos) {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            out.writeObject(baseDatos);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + archivo + ": " + e.getMessage());
        }
    }
}
