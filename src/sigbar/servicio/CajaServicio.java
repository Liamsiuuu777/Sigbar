package sigbar.servicio;

import sigbar.excepciones.OperacionInvalidaException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.CierreCaja;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Modulo;
import sigbar.modelo.Usuario;
import sigbar.modelo.Venta;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Resumen del turno y cierre de caja con arqueo de efectivo (RF-11). */
public class CajaServicio {
    private final BaseDatos bd;

    public CajaServicio(BaseDatos bd) {
        this.bd = bd;
    }

    private List<Venta> ventasAbiertas() {
        return bd.ventas().stream().filter(v -> !v.isCerrada()).toList();
    }

    public ResumenTurno resumenTurno(Usuario actor) {
        Permisos.exigir(actor, Modulo.CAJA);
        return calcularResumen();
    }

    private ResumenTurno calcularResumen() {
        Map<MedioPago, Long> porMedio = new EnumMap<>(MedioPago.class);
        for (MedioPago medio : MedioPago.values()) {
            porMedio.put(medio, 0L);
        }
        long total = 0;
        List<Venta> abiertas = ventasAbiertas();
        for (Venta v : abiertas) {
            porMedio.merge(v.getMedio(), v.getTotal(), Long::sum);
            total += v.getTotal();
        }
        return new ResumenTurno(abiertas.size(), porMedio, total);
    }

    /** Cierra el turno: compara el efectivo contado con el esperado y marca las ventas. */
    public CierreCaja cerrar(Usuario actor, long efectivoContado) {
        Permisos.exigir(actor, Modulo.CAJA);
        if (efectivoContado < 0) {
            throw new OperacionInvalidaException("El efectivo contado no puede ser negativo.");
        }
        ResumenTurno resumen = calcularResumen();
        if (resumen.numeroVentas() == 0) {
            throw new OperacionInvalidaException("No hay ventas abiertas para cerrar.");
        }
        long esperado = resumen.efectivoEsperado();
        CierreCaja cierre = new CierreCaja(LocalDateTime.now(), resumen.total(), esperado,
                efectivoContado, efectivoContado - esperado, actor.getNombre());
        ventasAbiertas().forEach(Venta::cerrar);
        bd.agregarCierre(cierre);
        return cierre;
    }

    public List<CierreCaja> cierres(Usuario actor) {
        Permisos.exigir(actor, Modulo.CAJA);
        return bd.cierres();
    }
}
