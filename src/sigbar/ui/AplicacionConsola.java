package sigbar.ui;

import sigbar.excepciones.SigbarException;
import sigbar.modelo.CierreCaja;
import sigbar.modelo.Comanda;
import sigbar.modelo.IngredienteReceta;
import sigbar.modelo.Insumo;
import sigbar.modelo.ItemPedido;
import sigbar.modelo.LineaComanda;
import sigbar.modelo.LineaOrden;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Merma;
import sigbar.modelo.Mesa;
import sigbar.modelo.Modulo;
import sigbar.modelo.OrdenCompra;
import sigbar.modelo.Producto;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.Rol;
import sigbar.modelo.Usuario;
import sigbar.modelo.Venta;
import sigbar.persistencia.Repositorio;
import sigbar.servicio.AutenticacionServicio;
import sigbar.servicio.CajaServicio;
import sigbar.servicio.CompraServicio;
import sigbar.servicio.InventarioServicio;
import sigbar.servicio.PedidoServicio;
import sigbar.servicio.Reporte;
import sigbar.servicio.ReporteServicio;
import sigbar.servicio.ResumenTurno;
import sigbar.servicio.SugerenciaCompra;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Interfaz de consola de SIGBAR. Solo se ocupa de mostrar menús y leer datos:
 * toda regla de negocio vive en los servicios.
 */
public class AplicacionConsola {
    private final BaseDatos bd;
    private final Repositorio repositorio;
    private final Consola io;
    private final AutenticacionServicio autenticacion;
    private final InventarioServicio inventario;
    private final PedidoServicio pedidos;
    private final CompraServicio compras;
    private final CajaServicio caja;
    private final ReporteServicio reportes;

    private Usuario sesion;
    private String mesaActual = "Mesa 1";

    public AplicacionConsola(BaseDatos bd, Repositorio repositorio, Consola io) {
        this.bd = bd;
        this.repositorio = repositorio;
        this.io = io;
        this.autenticacion = new AutenticacionServicio(bd);
        this.inventario = new InventarioServicio(bd);
        this.pedidos = new PedidoServicio(bd, inventario);
        this.compras = new CompraServicio(bd);
        this.caja = new CajaServicio(bd);
        this.reportes = new ReporteServicio(bd, inventario);
    }

    /** Ciclo principal: iniciar sesión, usar el sistema, cerrar sesión. */
    public void ejecutar() {
        io.println("==============================================");
        io.println(" SIGBAR - Sistema Integral de Gestión para");
        io.println(" Bares y Restaurantes  |  Versión Java (POO)");
        io.println("==============================================");
        try {
            while (true) {
                sesion = iniciarSesion();
                if (sesion == null) {
                    break;
                }
                menuPrincipal();
                sesion = null;
            }
        } catch (Consola.EntradaTerminadaException e) {
            io.println("\n(fin de la entrada)");
        }
        io.println("Hasta pronto.");
    }

    // ------------------------------------------------------------------ sesión
    private Usuario iniciarSesion() {
        while (true) {
            io.println("\n--- Iniciar sesión ---");
            List<Usuario> usuarios = bd.usuarios();
            for (int i = 0; i < usuarios.size(); i++) {
                Usuario u = usuarios.get(i);
                io.println(String.format(" %d. %s%s", i + 1, u,
                        u.isBloqueado() ? "  [BLOQUEADO]" : ""));
            }
            io.println(" 0. Salir del sistema");
            int opcion = io.leerEntero("Usuario: ", 0, usuarios.size());
            if (opcion == 0) {
                return null;
            }
            Usuario elegido = usuarios.get(opcion - 1);
            String pin = io.leer("PIN: ");
            try {
                Usuario u = autenticacion.ingresar(elegido.getId(), pin);
                guardar();
                io.println("Bienvenido, " + u + ".");
                return u;
            } catch (SigbarException e) {
                guardar();
                io.println("Error: " + e.getMessage());
            }
        }
    }

    private void menuPrincipal() {
        boolean salir = false;
        while (!salir) {
            List<Modulo> modulos = new ArrayList<>(sesion.modulosPermitidos());
            io.println("\n--- Menú principal (" + sesion + ") ---");
            for (int i = 0; i < modulos.size(); i++) {
                String aviso = "";
                if (modulos.get(i) == Modulo.COMPRAS && !inventario.stockBajo().isEmpty()) {
                    aviso = " (" + inventario.stockBajo().size() + " insumos bajos)";
                }
                io.println(" " + (i + 1) + ". " + modulos.get(i).etiqueta() + aviso);
            }
            io.println(" 0. Cerrar sesión");
            int opcion = io.leerEntero("Opción: ", 0, modulos.size());
            if (opcion == 0) {
                salir = true;
            } else {
                switch (modulos.get(opcion - 1)) {
                    case VENTAS -> menuVentas();
                    case INVENTARIO -> menuInventario();
                    case COMPRAS -> menuCompras();
                    case REPORTES -> mostrarReporte();
                    case CAJA -> menuCaja();
                    case USUARIOS -> menuUsuarios();
                }
            }
        }
    }

    /** Ejecuta una acción mostrando el mensaje de error de las reglas de negocio. */
    private void intentar(Runnable accion) {
        try {
            accion.run();
        } catch (SigbarException e) {
            io.println("Error: " + e.getMessage());
        }
        guardar();
    }

    private void guardar() {
        repositorio.guardar(bd);
    }

    // ------------------------------------------------------------------ ventas
    private void menuVentas() {
        boolean volver = false;
        while (!volver) {
            mostrarCuenta();
            io.println("\n[Ventas y comandas]");
            io.println(" 1. Cambiar de mesa");
            io.println(" 2. Agregar producto");
            io.println(" 3. Quitar producto pendiente");
            io.println(" 4. Enviar comanda a barra y cocina");
            if (sesion.puedeCobrar()) {
                io.println(" 5. Cobrar cuenta");
            }
            io.println(" 6. Cola de comandas");
            io.println(" 0. Volver");
            switch (io.leerEntero("Opción: ", 0, 6)) {
                case 0 -> volver = true;
                case 1 -> cambiarMesa();
                case 2 -> intentar(this::agregarProducto);
                case 3 -> intentar(this::quitarProducto);
                case 4 -> intentar(this::enviarComanda);
                case 5 -> intentar(this::cobrar);
                case 6 -> intentar(this::colaComandas);
                default -> { }
            }
        }
    }

    private void mostrarCuenta() {
        StringBuilder estado = new StringBuilder("\nMesas: ");
        for (Mesa m : bd.mesas()) {
            estado.append(m.getNombre()).append(m.estaOcupada() ? "*" : "").append("  ");
        }
        io.println(estado.toString().trim() + "   (* = ocupada)");
        Mesa mesa = bd.mesa(mesaActual);
        io.println("--- Cuenta: " + mesa.getNombre() + " ---");
        if (mesa.getItems().isEmpty()) {
            io.println("(sin pedidos)");
        }
        int n = 1;
        for (ItemPedido it : mesa.getItems()) {
            Producto p = bd.producto(it.getProductoId());
            io.println(String.format("%2d. %-14s x%-2d %10s  [%s]", n++, p.getNombre(),
                    it.getCantidad(), Formato.cop(p.getPrecio() * it.getCantidad()),
                    it.isEnviado() ? "Enviado" : "Pendiente"));
        }
        io.println("Total: " + Formato.cop(pedidos.totalMesa(mesaActual)));
    }

    private void cambiarMesa() {
        List<Mesa> mesas = new ArrayList<>(bd.mesas());
        for (int i = 0; i < mesas.size(); i++) {
            io.println(String.format(" %d. %s", i + 1, mesas.get(i).getNombre()));
        }
        int opcion = io.leerEntero("Mesa: ", 1, mesas.size());
        mesaActual = mesas.get(opcion - 1).getNombre();
    }

    private void agregarProducto() {
        List<Producto> menu = new ArrayList<>(bd.productos());
        for (int i = 0; i < menu.size(); i++) {
            Producto p = menu.get(i);
            String estado = inventario.hayDisponibilidad(p.getId(), 1) ? "" : "  [AGOTADO]";
            io.println(String.format(" %d. %-14s %9s  %s%s", i + 1, p.getNombre(),
                    Formato.cop(p.getPrecio()), p.getEstacion().etiqueta(), estado));
        }
        int opcion = io.leerEntero("Producto (0 cancela): ", 0, menu.size());
        if (opcion > 0) {
            pedidos.agregarProducto(sesion, mesaActual, menu.get(opcion - 1).getId());
            io.println("Agregado: " + menu.get(opcion - 1).getNombre());
        }
    }

    private void quitarProducto() {
        List<ItemPedido> items = bd.mesa(mesaActual).getItems();
        int numero = io.leerEntero("Número de ítem a quitar (0 cancela): ", 0, items.size());
        if (numero > 0) {
            pedidos.quitarItem(sesion, mesaActual, numero - 1);
            io.println("Ítem quitado.");
        }
    }

    private void enviarComanda() {
        for (Comanda c : pedidos.enviarComanda(sesion, mesaActual)) {
            io.println("Comanda #" + c.getId() + " enviada a " + c.getEstacion().etiqueta()
                    + ": " + detalle(c));
        }
    }

    private String detalle(Comanda c) {
        List<String> partes = new ArrayList<>();
        for (LineaComanda l : c.getLineas()) {
            partes.add(l.cantidad() + "x " + bd.producto(l.productoId()).getNombre());
        }
        return String.join(", ", partes);
    }

    private void cobrar() {
        pedidos.validarCobro(sesion, mesaActual);
        io.println("Total a cobrar: " + Formato.cop(pedidos.totalMesa(mesaActual)));
        MedioPago[] medios = MedioPago.values();
        for (int i = 0; i < medios.length; i++) {
            io.println(" " + (i + 1) + ". " + medios[i].etiqueta());
        }
        int opcion = io.leerEntero("Medio de pago (0 cancela): ", 0, medios.length);
        if (opcion > 0) {
            Venta v = pedidos.cobrar(sesion, mesaActual, medios[opcion - 1]);
            io.println("Venta #" + v.getId() + " registrada: " + Formato.cop(v.getTotal())
                    + " (" + v.getMedio().etiqueta() + "). La mesa quedó libre.");
        }
    }

    private void colaComandas() {
        List<Comanda> pendientes = pedidos.comandasPendientes();
        if (pendientes.isEmpty()) {
            io.println("No hay comandas pendientes.");
            return;
        }
        for (Comanda c : pendientes) {
            io.println(String.format(" #%d  %-8s %-7s %s", c.getId(), c.getMesa(),
                    c.getEstacion().etiqueta(), detalle(c)));
        }
        int id = io.leerEntero("Número de comanda lista (0 cancela): ", 0, Integer.MAX_VALUE);
        if (id > 0) {
            pedidos.marcarListaComanda(sesion, id);
            io.println("Comanda " + id + " marcada como lista.");
        }
    }

    // -------------------------------------------------------------- inventario
    private void menuInventario() {
        boolean volver = false;
        while (!volver) {
            mostrarInventario();
            io.println("\n[Inventario]");
            io.println(" 1. Ver recetas y márgenes");
            io.println(" 2. Registrar conteo físico");
            io.println(" 3. Registrar merma");
            io.println(" 4. Ver mermas y ajustes");
            io.println(" 0. Volver");
            switch (io.leerEntero("Opción: ", 0, 4)) {
                case 0 -> volver = true;
                case 1 -> mostrarRecetas();
                case 2 -> intentar(() -> pedirInsumo(true));
                case 3 -> intentar(() -> pedirInsumo(false));
                case 4 -> mostrarMermas();
                default -> { }
            }
        }
    }

    private void mostrarInventario() {
        io.println("\n--- Inventario de insumos y licores ---");
        io.println(String.format("%-22s %12s %9s  %-10s %8s", "Insumo", "Existencias",
                "Mínimo", "Estado", "Costo"));
        for (Insumo i : bd.insumos()) {
            String estado = i.agotado() ? "AGOTADO" : i.bajoMinimo() ? "STOCK BAJO" : "OK";
            io.println(String.format("%-22s %8s %-3s %9s  %-10s %8s", i.getNombre(),
                    Formato.cantidad(i.getStock()), i.getUnidad().simbolo(),
                    Formato.cantidad(i.getMinimo()), estado, Formato.cop(i.getCostoUnitario())));
        }
    }

    private void mostrarRecetas() {
        io.println("\n--- Recetas ---");
        for (Producto p : bd.productos()) {
            long costo = inventario.costoProducto(p.getId());
            long margen = Math.round((1 - (double) costo / p.getPrecio()) * 100);
            List<String> partes = new ArrayList<>();
            for (IngredienteReceta ing : p.getReceta()) {
                Insumo i = bd.insumo(ing.insumoId());
                partes.add(Formato.cantidad(ing.cantidad()) + " " + i.getUnidad().simbolo()
                        + " " + i.getNombre());
            }
            io.println(String.format("%-13s costo %8s | precio %8s | margen %d%%",
                    p.getNombre(), Formato.cop(costo), Formato.cop(p.getPrecio()), margen));
            io.println("    " + String.join(", ", partes));
        }
    }

    private void pedirInsumo(boolean esConteo) {
        List<Insumo> lista = new ArrayList<>(bd.insumos());
        for (int i = 0; i < lista.size(); i++) {
            io.println(String.format(" %2d. %-22s %s %s", i + 1, lista.get(i).getNombre(),
                    Formato.cantidad(lista.get(i).getStock()),
                    lista.get(i).getUnidad().simbolo()));
        }
        int opcion = io.leerEntero("Insumo (0 cancela): ", 0, lista.size());
        if (opcion == 0) {
            return;
        }
        Insumo insumo = lista.get(opcion - 1);
        if (esConteo) {
            double contado = io.leerNumero("Cantidad contada (" + insumo.getUnidad().simbolo()
                    + "): ");
            inventario.registrarConteo(sesion, insumo.getId(), contado);
            io.println("Conteo registrado. Existencias: " + Formato.cantidad(contado));
        } else {
            double cantidad = io.leerNumero("Cantidad perdida (" + insumo.getUnidad().simbolo()
                    + "): ");
            String[] motivos = {"Derrame", "Cortesía", "Vencimiento", "Error de preparación"};
            for (int i = 0; i < motivos.length; i++) {
                io.println(" " + (i + 1) + ". " + motivos[i]);
            }
            int motivo = io.leerEntero("Motivo: ", 1, motivos.length);
            inventario.registrarMerma(sesion, insumo.getId(), cantidad, motivos[motivo - 1]);
            io.println("Merma registrada.");
        }
    }

    private void mostrarMermas() {
        if (bd.mermas().isEmpty()) {
            io.println("Aún no hay mermas ni ajustes registrados.");
            return;
        }
        for (Merma m : bd.mermas()) {
            Insumo i = bd.insumo(m.insumoId());
            io.println(String.format("%s  %-20s %6s %-3s  %s (%s)", Formato.fecha(m.fecha()),
                    i.getNombre(), Formato.cantidad(m.cantidad()), i.getUnidad().simbolo(),
                    m.motivo(), m.usuario()));
        }
    }

    // ------------------------------------------------------------------ compras
    private void menuCompras() {
        boolean volver = false;
        while (!volver) {
            io.println("\n[Compras]");
            io.println(" 1. Ver sugerencias de compra");
            io.println(" 2. Generar orden de compra");
            io.println(" 3. Ver órdenes de compra");
            io.println(" 4. Recibir orden de compra");
            io.println(" 0. Volver");
            switch (io.leerEntero("Opción: ", 0, 4)) {
                case 0 -> volver = true;
                case 1 -> mostrarSugerencias();
                case 2 -> intentar(this::generarOrden);
                case 3 -> mostrarOrdenes();
                case 4 -> intentar(this::recibirOrden);
                default -> { }
            }
        }
    }

    private void mostrarSugerencias() {
        List<SugerenciaCompra> sugerencias = compras.sugerencias();
        if (sugerencias.isEmpty()) {
            io.println("Todos los insumos están por encima del mínimo.");
        }
        for (SugerenciaCompra s : sugerencias) {
            io.println(s.proveedor().nombre() + " (" + s.proveedor().telefono() + ")  total "
                    + Formato.cop(s.total()));
            for (LineaOrden l : s.lineas()) {
                Insumo i = bd.insumo(l.insumoId());
                io.println(String.format("    %-22s %8s %-3s %10s", i.getNombre(),
                        Formato.cantidad(l.cantidad()), i.getUnidad().simbolo(),
                        Formato.cop(l.subtotal())));
            }
        }
    }

    private void generarOrden() {
        List<SugerenciaCompra> sugerencias = compras.sugerencias();
        if (sugerencias.isEmpty()) {
            io.println("No hay insumos por pedir.");
            return;
        }
        for (int i = 0; i < sugerencias.size(); i++) {
            io.println(" " + (i + 1) + ". " + sugerencias.get(i).proveedor().nombre()
                    + "  " + Formato.cop(sugerencias.get(i).total()));
        }
        int opcion = io.leerEntero("Proveedor (0 cancela): ", 0, sugerencias.size());
        if (opcion > 0) {
            OrdenCompra o = compras.generarOrden(sesion,
                    sugerencias.get(opcion - 1).proveedor().id());
            io.println("Orden de compra #" + o.getId() + " generada por " + Formato.cop(o.getTotal()));
        }
    }

    private void mostrarOrdenes() {
        if (bd.ordenes().isEmpty()) {
            io.println("No hay órdenes de compra.");
        }
        for (OrdenCompra o : bd.ordenes()) {
            io.println(String.format(" #%d  %-28s %10s  %s", o.getId(),
                    bd.proveedor(o.getProveedorId()).nombre(), Formato.cop(o.getTotal()),
                    o.getEstado()));
        }
    }

    private void recibirOrden() {
        mostrarOrdenes();
        int id = io.leerEntero("Número de orden recibida (0 cancela): ", 0, Integer.MAX_VALUE);
        if (id > 0) {
            compras.recibirOrden(sesion, id);
            io.println("Orden " + id + " recibida. Inventario actualizado.");
        }
    }

    // ----------------------------------------------------------------- reportes
    private void mostrarReporte() {
        intentar(() -> {
            Reporte r = reportes.generar(sesion);
            io.println("\n--- Reportes ---");
            io.println("Ventas totales:   " + Formato.cop(r.ventasTotales()));
            io.println("Número de ventas: " + r.numeroVentas());
            io.println("Ticket promedio:  " + Formato.cop(r.ticketPromedio()));
            io.println("Margen bruto:     " + r.margenBrutoPorcentaje() + "%");
            io.println("\nProductos más vendidos:");
            for (Map.Entry<String, Integer> e : r.topProductos().entrySet()) {
                io.println(String.format("  %-14s %3d  %s", e.getKey(), e.getValue(),
                        "#".repeat(e.getValue())));
            }
            io.println("\nVentas por medio de pago:");
            r.porMedio().forEach((medio, valor) ->
                    io.println(String.format("  %-14s %10s", medio.etiqueta(),
                            Formato.cop(valor))));
            io.println("\nPérdidas por mermas: " + Formato.cop(r.perdidasPorMermas()));
            io.println("Insumos con stock bajo: " + r.insumosBajoMinimo());
        });
    }

    // --------------------------------------------------------------------- caja
    private void menuCaja() {
        boolean volver = false;
        while (!volver) {
            io.println("\n[Cierre de caja]");
            io.println(" 1. Ver turno actual");
            io.println(" 2. Cerrar caja");
            io.println(" 3. Ver cierres anteriores");
            io.println(" 0. Volver");
            switch (io.leerEntero("Opción: ", 0, 3)) {
                case 0 -> volver = true;
                case 1 -> intentar(this::mostrarTurno);
                case 2 -> intentar(this::cerrarCaja);
                case 3 -> intentar(this::mostrarCierres);
                default -> { }
            }
        }
    }

    private void mostrarTurno() {
        ResumenTurno t = caja.resumenTurno(sesion);
        io.println("Ventas del turno: " + t.numeroVentas());
        t.porMedio().forEach((medio, valor) ->
                io.println(String.format("  %-14s %10s", medio.etiqueta(), Formato.cop(valor))));
        io.println("Total vendido: " + Formato.cop(t.total()));
        io.println("Efectivo esperado: " + Formato.cop(t.efectivoEsperado()));
    }

    private void cerrarCaja() {
        mostrarTurno();
        long contado = Math.round(io.leerNumero("Efectivo contado: "));
        CierreCaja c = caja.cerrar(sesion, contado);
        io.println("Caja cerrada. Esperado " + Formato.cop(c.esperado()) + ", contado "
                + Formato.cop(c.contado()) + ", diferencia " + Formato.cop(c.diferencia()) + ".");
    }

    private void mostrarCierres() {
        List<CierreCaja> cierres = caja.cierres(sesion);
        if (cierres.isEmpty()) {
            io.println("Aún no hay cierres.");
        }
        for (CierreCaja c : cierres) {
            io.println(String.format("%s  ventas %10s  esperado %10s  contado %10s  dif %10s",
                    Formato.fecha(c.fecha()), Formato.cop(c.total()), Formato.cop(c.esperado()),
                    Formato.cop(c.contado()), Formato.cop(c.diferencia())));
        }
    }

    // ----------------------------------------------------------------- usuarios
    private void menuUsuarios() {
        boolean volver = false;
        while (!volver) {
            io.println("\n[Usuarios]");
            for (Usuario u : bd.usuarios()) {
                io.println("  " + u.getId() + "  " + u + (u.isBloqueado() ? "  [BLOQUEADO]" : ""));
            }
            io.println(" 1. Registrar usuario");
            io.println(" 2. Desbloquear usuario");
            io.println(" 0. Volver");
            switch (io.leerEntero("Opción: ", 0, 2)) {
                case 0 -> volver = true;
                case 1 -> intentar(this::registrarUsuario);
                case 2 -> intentar(this::desbloquearUsuario);
                default -> { }
            }
        }
    }

    private void registrarUsuario() {
        String nombre = io.leer("Nombre: ");
        Rol[] roles = Rol.values();
        for (int i = 0; i < roles.length; i++) {
            io.println(" " + (i + 1) + ". " + roles[i].etiqueta());
        }
        int rol = io.leerEntero("Rol: ", 1, roles.length);
        String pin = io.leer("PIN (4 a 8 dígitos): ");
        Usuario nuevo = autenticacion.registrar(sesion, nombre, roles[rol - 1], pin);
        io.println("Usuario registrado: " + nuevo);
    }

    private void desbloquearUsuario() {
        String id = io.leer("Id del usuario a desbloquear: ");
        autenticacion.desbloquear(sesion, id);
        io.println("Usuario desbloqueado.");
    }
}
