package sigbar.ui;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Utilidades para mostrar valores con el formato colombiano. */
public final class Formato {
    private static final Locale CO = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() {
    }

    /** Pesos colombianos con separador de miles, por ejemplo $76.000. */
    public static String cop(long valor) {
        NumberFormat miles = NumberFormat.getIntegerInstance(CO);
        return (valor < 0 ? "-$" : "$") + miles.format(Math.abs(valor));
    }

    /** Cantidad sin decimales si es entera. */
    public static String cantidad(double valor) {
        NumberFormat miles = NumberFormat.getIntegerInstance(CO);
        if (valor == Math.rint(valor)) {
            return miles.format((long) valor);
        }
        return String.format(CO, "%.1f", valor);
    }

    public static String fecha(LocalDateTime fecha) {
        return FECHA.format(fecha);
    }
}
