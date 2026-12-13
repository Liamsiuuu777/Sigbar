package sigbar;

import sigbar.excepciones.PersistenciaException;
import sigbar.modelo.BaseDatos;
import sigbar.persistencia.Repositorio;
import sigbar.persistencia.RepositorioArchivo;
import sigbar.persistencia.RepositorioMemoria;
import sigbar.servicio.DatosDemo;
import sigbar.ui.AplicacionConsola;
import sigbar.ui.Consola;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Punto de entrada.
 *
 * Opciones: --demo restablece los datos de demostración; --memoria no escribe en disco;
 * --guion lee la entrada desde un archivo redirigido y repite lo leído en la salida.
 */
public class Main {

    public static void main(String[] args) {
        List<String> opciones = Arrays.asList(args);
        boolean restablecer = opciones.contains("--demo");
        boolean enMemoria = opciones.contains("--memoria");
        boolean guion = opciones.contains("--guion");

        Repositorio repositorio = enMemoria
                ? new RepositorioMemoria()
                : new RepositorioArchivo(Path.of("sigbar.dat"));

        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        BaseDatos bd = null;
        if (!restablecer) {
            try {
                bd = repositorio.cargar().orElse(null);
            } catch (PersistenciaException e) {
                salida.println("Aviso: " + e.getMessage() + " Se cargarán datos de demostración.");
            }
        }
        if (bd == null) {
            bd = DatosDemo.crear();
            repositorio.guardar(bd);
        }

        new AplicacionConsola(bd, repositorio, new Consola(System.in, salida, guion)).ejecutar();
    }
}
