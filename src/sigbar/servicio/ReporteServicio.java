package sigbar.servicio;

import sigbar.modelo.BaseDatos;
import sigbar.modelo.LineaVenta;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Merma;
import sigbar.modelo.Modulo;
import sigbar.modelo.Usuario;
import sigbar.modelo.Venta;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Calcula los indicadores de ventas, margen, productos y mermas (RF-10). */
public class ReporteServicio {
    private final BaseDatos bd;
    private final InventarioServicio inventario;

    public ReporteServicio(BaseDatos bd, InventarioServicio inventario) {
        this.bd = bd;
        this.inventario = inventario;
    }

    public Reporte generar(Usuario actor) {
        Permisos.exigir(actor, Modulo.REPORTES);

        long total = 0;
        long costo = 0;
        Map<String, Integer> unidades = new LinkedHashMap<>();
        Map<MedioPago, Long> porMedio = new EnumMap<>(MedioPago.class);
        for (Venta v : bd.ventas()) {
            total += v.getTotal();
            costo += v.getCosto();
            porMedio.merge(v.getMedio(), v.getTotal(), Long::sum);
            for (LineaVenta l : v.getLineas()) {
                unidades.merge(l.productoId(), l.cantidad(), Integer::sum);
            }
        }

        List<Map.Entry<String, Integer>> orden = new ArrayList<>(unidades.entrySet());
        orden.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        Map<String, Integer> top = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : orden) {
            top.put(bd.producto(e.getKey()).getNombre(), e.getValue());
        }

        double perdidas = 0;
        for (Merma m : bd.mermas()) {
            perdidas += m.cantidad() * bd.insumo(m.insumoId()).getCostoUnitario();
        }

        int numero = bd.ventas().size();
        long ticket = numero == 0 ? 0 : Math.round((double) total / numero);
        int margen = total == 0 ? 0 : (int) Math.round((1 - (double) costo / total) * 100);
        return new Reporte(total, numero, ticket, margen, top, porMedio,
                Math.round(perdidas), inventario.stockBajo().size());
    }
}
