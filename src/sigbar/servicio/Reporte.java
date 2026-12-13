package sigbar.servicio;

import sigbar.modelo.MedioPago;

import java.util.Map;

/**
 * Indicadores del panel de reportes (RF-10).
 *
 * @param topProductos producto (nombre) y unidades vendidas, de mayor a menor
 */
public record Reporte(long ventasTotales, int numeroVentas, long ticketPromedio,
                      int margenBrutoPorcentaje, Map<String, Integer> topProductos,
                      Map<MedioPago, Long> porMedio, long perdidasPorMermas,
                      int insumosBajoMinimo) {
}
