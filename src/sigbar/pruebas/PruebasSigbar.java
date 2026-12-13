package sigbar.pruebas;

import sigbar.excepciones.AutenticacionException;
import sigbar.excepciones.InventarioInsuficienteException;
import sigbar.excepciones.OperacionInvalidaException;
import sigbar.excepciones.PermisoDenegadoException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.CierreCaja;
import sigbar.modelo.Comanda;
import sigbar.modelo.Insumo;
import sigbar.modelo.ItemPedido;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Modulo;
import sigbar.modelo.OrdenCompra;
import sigbar.modelo.Rol;
import sigbar.modelo.Usuario;
import sigbar.modelo.Venta;
import sigbar.persistencia.RepositorioArchivo;
import sigbar.persistencia.RepositorioMemoria;
import sigbar.servicio.AutenticacionServicio;
import sigbar.servicio.CajaServicio;
import sigbar.servicio.CompraServicio;
import sigbar.servicio.DatosDemo;
import sigbar.servicio.InventarioServicio;
import sigbar.servicio.PedidoServicio;
import sigbar.servicio.Reporte;
import sigbar.servicio.ReporteServicio;
import sigbar.servicio.SugerenciaCompra;
import sigbar.ui.AplicacionConsola;
import sigbar.ui.Consola;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Pruebas funcionales del sistema, sin librerías externas. Cada caso arma un entorno
 * nuevo con los datos de demostración, ejecuta una operación y verifica el resultado.
 *
 * Uso: java -cp out sigbar.pruebas.PruebasSigbar [archivo_para_guardar_la_sesion]
 */
public class PruebasSigbar {
    private static int aprobados;
    private static int fallidos;
    private static String detalle = "";
    private static String archivoSesion;

    private interface Caso {
        void ejecutar() throws Exception;
    }

    /** Entorno de prueba: datos de demostración y todos los servicios. */
    private static final class Entorno {
        final BaseDatos bd = DatosDemo.crear();
        final AutenticacionServicio auth = new AutenticacionServicio(bd);
        final InventarioServicio inv = new InventarioServicio(bd);
        final PedidoServicio pedidos = new PedidoServicio(bd, inv);
        final CompraServicio compras = new CompraServicio(bd);
        final CajaServicio caja = new CajaServicio(bd);
        final ReporteServicio reportes = new ReporteServicio(bd, inv);
        final Usuario admin = bd.buscarUsuario("u1").orElseThrow();
        final Usuario mesero = bd.buscarUsuario("u2").orElseThrow();
        final Usuario cajero = bd.buscarUsuario("u3").orElseThrow();

        double stock(String insumoId) {
            return bd.insumo(insumoId).getStock();
        }
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        archivoSesion = args.length > 0 ? args[0] : null;
        System.out.println("ID | Requisito | Resultado | Caso de prueba | Dato verificado");

        caso("CP-01", "RF-01", "Ingreso con PIN correcto devuelve el usuario y su rol", () -> {
            Entorno e = new Entorno();
            Usuario u = e.auth.ingresar("u2", "1234");
            igual(Rol.MESERO, u.rol());
            detalle = "rol = " + u.rol().etiqueta();
        });

        caso("CP-02", "RF-01", "Un PIN incorrecto es rechazado y informa los intentos", () -> {
            Entorno e = new Entorno();
            AutenticacionException ex = lanza(AutenticacionException.class,
                    () -> e.auth.ingresar("u2", "0000"));
            afirmar(ex.getMessage().contains("Intentos restantes: 2"), ex.getMessage());
            detalle = ex.getMessage();
        });

        caso("CP-03", "RF-01, RF-13", "Tres fallos bloquean al usuario; el administrador lo desbloquea", () -> {
            Entorno e = new Entorno();
            for (int i = 0; i < 3; i++) {
                lanza(AutenticacionException.class, () -> e.auth.ingresar("u3", "9999"));
            }
            afirmar(e.cajero.isBloqueado(), "debería estar bloqueado");
            lanza(AutenticacionException.class, () -> e.auth.ingresar("u3", "1234"));
            e.auth.desbloquear(e.admin, "u3");
            Usuario u = e.auth.ingresar("u3", "1234");
            igual("Laura", u.getNombre());
            detalle = "bloqueo tras 3 fallos y acceso restablecido";
        });

        caso("CP-04", "RF-12", "El administrador registra usuarios con validación de datos", () -> {
            Entorno e = new Entorno();
            Usuario nuevo = e.auth.registrar(e.admin, "Marta", Rol.CAJERO, "5678");
            igual("u4", nuevo.getId());
            igual("Marta", e.auth.ingresar("u4", "5678").getNombre());
            lanza(OperacionInvalidaException.class,
                    () -> e.auth.registrar(e.admin, "Pedro", Rol.MESERO, "12"));
            lanza(OperacionInvalidaException.class,
                    () -> e.auth.registrar(e.admin, "carlos", Rol.MESERO, "4321"));
            detalle = "alta correcta; PIN corto y nombre repetido rechazados";
        });

        caso("CP-05", "RF-01", "Cada rol accede solo a sus módulos; el mesero no registra usuarios", () -> {
            Entorno e = new Entorno();
            igual(EnumSet.of(Modulo.VENTAS), e.mesero.modulosPermitidos());
            igual(EnumSet.of(Modulo.VENTAS, Modulo.CAJA), e.cajero.modulosPermitidos());
            igual(6, e.admin.modulosPermitidos().size());
            lanza(PermisoDenegadoException.class,
                    () -> e.auth.registrar(e.mesero, "Ana", Rol.MESERO, "1111"));
            detalle = "mesero 1 módulo, cajero 2, administrador 6";
        });

        caso("CP-06", "RF-01", "El PIN no se guarda en texto plano", () -> {
            Entorno e = new Entorno();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(e.mesero);
            }
            String contenido = new String(bytes.toByteArray(), StandardCharsets.ISO_8859_1);
            afirmar(!contenido.contains("1234"), "el PIN aparece en texto plano");
            afirmar(e.mesero.verificarPin("1234"), "debe verificar el PIN correcto");
            detalle = "PBKDF2 con sal; no aparece '1234' en el objeto serializado";
        });

        caso("CP-07", "RF-02", "Agregar productos a una mesa y calcular el total", () -> {
            Entorno e = new Entorno();
            cargarMesa3(e);
            igual(76000L, e.pedidos.totalMesa("Mesa 3"));
            detalle = "2 mojitos + 1 hamburguesa = $76.000";
        });

        caso("CP-08", "RF-03", "Enviar comanda crea una por estación y marca los ítems", () -> {
            Entorno e = new Entorno();
            cargarMesa3(e);
            List<Comanda> comandas = e.pedidos.enviarComanda(e.mesero, "Mesa 3");
            igual(2, comandas.size());
            afirmar(!e.bd.mesa("Mesa 3").hayPendientes(), "no deben quedar pendientes");
            lanza(OperacionInvalidaException.class,
                    () -> e.pedidos.enviarComanda(e.mesero, "Mesa 3"));
            detalle = "comandas: " + comandas.get(0).getEstacion() + " y "
                    + comandas.get(1).getEstacion();
        });

        caso("CP-09", "RF-03", "La cola de comandas muestra solo las pendientes", () -> {
            Entorno e = new Entorno();
            cargarMesa3(e);
            e.pedidos.enviarComanda(e.mesero, "Mesa 3");
            igual(2, e.pedidos.comandasPendientes().size());
            e.pedidos.marcarListaComanda(e.mesero, 1);
            igual(1, e.pedidos.comandasPendientes().size());
            detalle = "2 pendientes; al marcar una quedan 1";
        });

        caso("CP-10", "RF-04", "El mesero no cobra; el cajero cobra y la mesa queda libre", () -> {
            Entorno e = new Entorno();
            cargarMesa3(e);
            e.pedidos.enviarComanda(e.mesero, "Mesa 3");
            lanza(PermisoDenegadoException.class,
                    () -> e.pedidos.cobrar(e.mesero, "Mesa 3", MedioPago.TARJETA));
            Venta v = e.pedidos.cobrar(e.cajero, "Mesa 3", MedioPago.TARJETA);
            igual(76000L, v.getTotal());
            igual(9, e.bd.ventas().size());
            afirmar(!e.bd.mesa("Mesa 3").estaOcupada(), "la mesa debe quedar libre");
            detalle = "venta #" + v.getId() + " por $76.000";
        });

        caso("CP-11", "RF-04", "No se cobra una cuenta vacía ni con productos sin enviar", () -> {
            Entorno e = new Entorno();
            lanza(OperacionInvalidaException.class,
                    () -> e.pedidos.cobrar(e.cajero, "Mesa 4", MedioPago.EFECTIVO));
            e.pedidos.agregarProducto(e.mesero, "Mesa 4", "cerv");
            lanza(OperacionInvalidaException.class,
                    () -> e.pedidos.cobrar(e.cajero, "Mesa 4", MedioPago.EFECTIVO));
            detalle = "cuenta vacía y cuenta con ítem pendiente rechazadas";
        });

        caso("CP-12", "RF-05", "Al enviar la comanda se descuentan los insumos de la receta", () -> {
            Entorno e = new Entorno();
            double ron = e.stock("ron");
            double menta = e.stock("menta");
            double limon = e.stock("limon");
            cargarMesa3(e);
            e.pedidos.enviarComanda(e.mesero, "Mesa 3");
            igual(ron - 120, e.stock("ron"));
            igual(menta - 16, e.stock("menta"));
            igual(limon - 2, e.stock("limon"));
            detalle = "2 mojitos: ron -120 ml, menta -16 g, limón -2 und";
        });

        caso("CP-13", "RF-06", "Un producto sin existencias no se puede agregar", () -> {
            Entorno e = new Entorno();
            e.inv.registrarConteo(e.admin, "cerveza", 0);
            lanza(InventarioInsuficienteException.class,
                    () -> e.pedidos.agregarProducto(e.mesero, "Mesa 2", "cerv"));
            detalle = "cerveza agotada: venta bloqueada";
        });

        caso("CP-14", "RF-06", "El consumo acumulado se valida y el descuento es todo o nada", () -> {
            Entorno e = new Entorno();
            e.inv.registrarConteo(e.admin, "ron", 100);
            double tonica = e.stock("tonica");
            e.pedidos.agregarProducto(e.mesero, "Mesa 2", "mojito");
            e.pedidos.agregarProducto(e.mesero, "Mesa 2", "cuba");
            lanza(InventarioInsuficienteException.class,
                    () -> e.pedidos.enviarComanda(e.mesero, "Mesa 2"));
            igual(100.0, e.stock("ron"));
            igual(tonica, e.stock("tonica"));
            igual(2, e.bd.mesa("Mesa 2").pendientes().size());
            detalle = "ron 100 ml no alcanza para 2 tragos (120 ml); nada se descontó";
        });

        caso("CP-15", "RF-07", "El conteo físico ajusta las existencias y deja registro", () -> {
            Entorno e = new Entorno();
            double antes = e.stock("limon");
            e.inv.registrarConteo(e.admin, "limon", antes - 5);
            igual(antes - 5, e.stock("limon"));
            igual(5.0, e.bd.mermas().get(0).cantidad());
            e.inv.registrarConteo(e.admin, "limon", antes);
            igual(0.0, e.bd.mermas().get(1).cantidad());
            detalle = "faltante de 5 und registrado como pérdida; sobrante sin pérdida";
        });

        caso("CP-16", "RF-07", "La merma descuenta existencias y suma al reporte de pérdidas", () -> {
            Entorno e = new Entorno();
            lanza(OperacionInvalidaException.class,
                    () -> e.inv.registrarMerma(e.admin, "limon", 1000, "Derrame"));
            e.inv.registrarMerma(e.admin, "limon", 10, "Vencimiento");
            Reporte r = e.reportes.generar(e.admin);
            igual(3000L, r.perdidasPorMermas());
            detalle = "10 limones x $300 = $3.000 de pérdida";
        });

        caso("CP-17", "RF-08", "Un insumo bajo el mínimo genera sugerencia por proveedor", () -> {
            Entorno e = new Entorno();
            e.inv.registrarConteo(e.admin, "limon", 5);
            List<SugerenciaCompra> sugerencias = e.compras.sugerencias();
            igual(1, sugerencias.size());
            igual("p3", sugerencias.get(0).proveedor().id());
            igual(35.0, sugerencias.get(0).lineas().get(0).cantidad());
            igual(10500L, sugerencias.get(0).total());
            detalle = "limón: pedir 35 und a Plaza de Mercado por $10.500";
        });

        caso("CP-18", "RF-08", "La orden no se duplica y exige permiso de compras", () -> {
            Entorno e = new Entorno();
            e.inv.registrarConteo(e.admin, "limon", 5);
            lanza(PermisoDenegadoException.class, () -> e.compras.generarOrden(e.mesero, "p3"));
            OrdenCompra o = e.compras.generarOrden(e.admin, "p3");
            afirmar(e.compras.sugerencias().isEmpty(), "no debe volver a sugerir lo ya pedido");
            detalle = "orden #" + o.getId() + " pendiente; sin sugerencias repetidas";
        });

        caso("CP-19", "RF-09", "Recibir una orden suma al inventario y solo se puede una vez", () -> {
            Entorno e = new Entorno();
            e.inv.registrarConteo(e.admin, "limon", 5);
            OrdenCompra o = e.compras.generarOrden(e.admin, "p3");
            e.compras.recibirOrden(e.admin, o.getId());
            igual(40.0, e.stock("limon"));
            igual(OrdenCompra.Estado.RECIBIDA, o.getEstado());
            lanza(OperacionInvalidaException.class,
                    () -> e.compras.recibirOrden(e.admin, o.getId()));
            detalle = "limón de 5 a 40 und; segunda recepción rechazada";
        });

        caso("CP-20", "RF-10", "El reporte coincide con la suma de las ventas de demostración", () -> {
            Entorno e = new Entorno();
            Reporte r = e.reportes.generar(e.admin);
            igual(414000L, r.ventasTotales());
            igual(8, r.numeroVentas());
            igual(51750L, r.ticketPromedio());
            igual(80, r.margenBrutoPorcentaje());
            igual(182000L, r.porMedio().get(MedioPago.EFECTIVO));
            igual(180000L, r.porMedio().get(MedioPago.TARJETA));
            igual(52000L, r.porMedio().get(MedioPago.TRANSFERENCIA));
            igual("Cerveza", r.topProductos().keySet().iterator().next());
            detalle = "total $414.000; ticket $51.750; margen 80 %; más vendido: Cerveza (6)";
        });

        caso("CP-21", "RF-10", "Solo el administrador consulta los reportes", () -> {
            Entorno e = new Entorno();
            lanza(PermisoDenegadoException.class, () -> e.reportes.generar(e.mesero));
            lanza(PermisoDenegadoException.class, () -> e.reportes.generar(e.cajero));
            detalle = "mesero y cajero denegados";
        });

        caso("CP-22", "RF-11", "El cierre de caja concilia el efectivo y cierra las ventas", () -> {
            Entorno e = new Entorno();
            igual(182000L, e.caja.resumenTurno(e.cajero).efectivoEsperado());
            CierreCaja c = e.caja.cerrar(e.cajero, 100000);
            igual(-82000L, c.diferencia());
            afirmar(e.bd.ventas().stream().allMatch(Venta::isCerrada), "ventas sin cerrar");
            lanza(OperacionInvalidaException.class, () -> e.caja.cerrar(e.cajero, 0));
            detalle = "esperado $182.000, contado $100.000, diferencia -$82.000";
        });

        caso("CP-23", "RF-11", "El mesero no puede cerrar la caja", () -> {
            Entorno e = new Entorno();
            lanza(PermisoDenegadoException.class, () -> e.caja.cerrar(e.mesero, 0));
            detalle = "mesero denegado";
        });

        caso("CP-24", "RNF-persistencia", "Guardar y cargar conserva ventas, inventario y usuarios", () -> {
            Entorno e = new Entorno();
            Path temporal = Files.createTempFile("sigbar", ".dat");
            try {
                RepositorioArchivo repo = new RepositorioArchivo(temporal);
                e.inv.registrarMerma(e.admin, "limon", 4, "Derrame");
                repo.guardar(e.bd);
                BaseDatos leida = repo.cargar().orElseThrow();
                igual(e.bd.ventas().size(), leida.ventas().size());
                igual(e.stock("limon"), leida.insumo("limon").getStock());
                igual("Laura", new AutenticacionServicio(leida).ingresar("u3", "1234").getNombre());
                detalle = "8 ventas, existencias y PIN verificados tras recargar";
            } finally {
                Files.deleteIfExists(temporal);
            }
        });

        caso("CP-25", "CA-03", "El inventario del sistema coincide con el consumo esperado", () -> {
            BaseDatos bd = DatosDemo.crear();
            InventarioServicio inv = new InventarioServicio(bd);
            PedidoServicio pedidos = new PedidoServicio(bd, inv);
            Map<String, Double> esperado = new LinkedHashMap<>();
            for (Insumo i : bd.insumos()) {
                esperado.put(i.getId(), i.getStock());
            }
            Random azar = new Random(42);
            List<String> ids = bd.productos().stream().map(p -> p.getId()).toList();
            int hechas = 0;
            for (int n = 0; n < 60; n++) {
                String id = ids.get(azar.nextInt(ids.size()));
                int cantidad = 1 + azar.nextInt(3);
                List<ItemPedido> items = List.of(new ItemPedido(id, cantidad));
                if (!inv.hayDisponibilidad(id, cantidad)) {
                    continue;
                }
                pedidos.registrarVentaDirecta("Mesa 5", items, MedioPago.EFECTIVO, "Prueba");
                bd.producto(id).getReceta().forEach(ing ->
                        esperado.merge(ing.insumoId(), -ing.cantidad() * cantidad, Double::sum));
                hechas++;
            }
            for (Insumo i : bd.insumos()) {
                igual(esperado.get(i.getId()), i.getStock());
                afirmar(i.getStock() >= 0, "stock negativo en " + i.getNombre());
            }
            detalle = hechas + " ventas simuladas; diferencia 0 % en los 12 insumos";
        });

        caso("CP-26", "CA-02", "Tiempo de procesamiento de enviar y cobrar una cuenta", () -> {
            Entorno e = new Entorno();
            cargarMesa3(e);
            long inicio = System.nanoTime();
            e.pedidos.enviarComanda(e.mesero, "Mesa 3");
            e.pedidos.cobrar(e.cajero, "Mesa 3", MedioPago.EFECTIVO);
            double ms = (System.nanoTime() - inicio) / 1_000_000.0;
            afirmar(ms < 100, "tardó " + ms + " ms");
            detalle = String.format("%.2f ms (solo procesamiento, sin tiempo humano)", ms);
        });

        caso("CP-27", "RF-01 a RF-13", "Sesión completa de consola con tres roles", () -> {
            String guion = String.join("\n",
                    "2", "1234", "1", "1", "3", "2", "1", "2", "1", "2", "6", "4", "5", "0", "0",
                    "3", "1234", "1", "1", "3", "5", "2", "0", "2", "2", "182000", "0", "0",
                    "1", "1234", "2", "3", "5", "25", "1", "0", "3", "1", "2", "1", "4", "1", "0",
                    "4", "6", "1", "Marta", "3", "5678", "0", "0", "0");
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            PrintStream impresora = new PrintStream(salida, true, StandardCharsets.UTF_8);
            BaseDatos bd = DatosDemo.crear();
            Consola io = new Consola(new ByteArrayInputStream(
                    guion.getBytes(StandardCharsets.UTF_8)), impresora, true);
            new AplicacionConsola(bd, new RepositorioMemoria(), io).ejecutar();
            String texto = salida.toString(StandardCharsets.UTF_8);
            if (archivoSesion != null) {
                Files.writeString(Path.of(archivoSesion), texto);
            }
            for (String esperado : List.of("Comanda #1 enviada a Barra", "no puede cobrar",
                    "Venta #9 registrada: $76.000", "Caja cerrada", "Merma registrada",
                    "Orden de compra #1 generada", "Orden 1 recibida",
                    "Usuario registrado: Marta (Cajero)", "Hasta pronto.")) {
                afirmar(texto.contains(esperado), "No aparece en la salida: " + esperado);
            }
            detalle = "9 acciones verificadas en la salida de consola";
        });

        System.out.println();
        System.out.println("Resumen: " + aprobados + " aprobados, " + fallidos + " fallidos, "
                + (aprobados + fallidos) + " casos.");
        if (fallidos > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------ utilidades
    private static void cargarMesa3(Entorno e) {
        e.pedidos.agregarProducto(e.mesero, "Mesa 3", "mojito");
        e.pedidos.agregarProducto(e.mesero, "Mesa 3", "mojito");
        e.pedidos.agregarProducto(e.mesero, "Mesa 3", "hamb");
    }

    private static void caso(String id, String requisito, String descripcion, Caso caso) {
        detalle = "";
        try {
            caso.ejecutar();
            aprobados++;
            System.out.println(id + " | " + requisito + " | APROBADO | " + descripcion + " | "
                    + detalle);
        } catch (Throwable t) {
            fallidos++;
            System.out.println(id + " | " + requisito + " | FALLÓ | " + descripcion + " | "
                    + t);
        }
    }

    private static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void igual(Object esperado, Object real) {
        if (!esperado.equals(real)) {
            throw new AssertionError("esperado <" + esperado + "> pero fue <" + real + ">");
        }
    }

    private static <T extends Throwable> T lanza(Class<T> tipo, Runnable accion) {
        try {
            accion.run();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return tipo.cast(t);
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y llegó " + t);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y no se lanzó nada");
    }
}
