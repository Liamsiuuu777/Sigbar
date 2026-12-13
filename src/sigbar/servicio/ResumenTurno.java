package sigbar.servicio;

import sigbar.modelo.MedioPago;

import java.util.Map;

/** Ventas acumuladas desde el último cierre de caja. */
public record ResumenTurno(int numeroVentas, Map<MedioPago, Long> porMedio, long total) {

    /** Efectivo que debería haber en la caja. */
    public long efectivoEsperado() {
        return porMedio.get(MedioPago.EFECTIVO);
    }
}
