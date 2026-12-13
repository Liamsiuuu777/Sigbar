package sigbar.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Entrada y salida de texto. Recibe los flujos por parámetro para poder probarla. */
public class Consola {

    /** Se lanza cuando se acaba la entrada (por ejemplo, al terminar un guion de prueba). */
    public static class EntradaTerminadaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final Scanner entrada;
    private final PrintStream salida;
    private final boolean eco;

    /**
     * @param eco si es verdadero, repite en la salida lo leído; sirve cuando la entrada
     *            viene de un guion y no del teclado (el teclado ya muestra lo que se digita)
     */
    public Consola(InputStream entrada, PrintStream salida, boolean eco) {
        this.entrada = new Scanner(entrada, StandardCharsets.UTF_8);
        this.salida = salida;
        this.eco = eco;
    }

    public void println(String texto) {
        salida.println(texto);
    }

    public String leer(String indicacion) {
        salida.print(indicacion);
        if (!entrada.hasNextLine()) {
            throw new EntradaTerminadaException();
        }
        String linea = entrada.nextLine().trim();
        if (eco) {
            salida.println(linea);
        }
        return linea;
    }

    /** Pide un entero dentro del rango; repite hasta que sea válido. */
    public int leerEntero(String indicacion, int minimo, int maximo) {
        while (true) {
            String texto = leer(indicacion);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se informa más abajo
            }
            println("Opción no válida. Digite un número entre " + minimo + " y " + maximo + ".");
        }
    }

    /** Pide un número mayor o igual a cero; repite hasta que sea válido. */
    public double leerNumero(String indicacion) {
        while (true) {
            String texto = leer(indicacion).replace(',', '.');
            try {
                double valor = Double.parseDouble(texto);
                if (valor >= 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se informa más abajo
            }
            println("Valor no válido. Digite un número mayor o igual a cero.");
        }
    }
}
