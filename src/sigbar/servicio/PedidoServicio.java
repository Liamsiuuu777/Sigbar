package sigbar.servicio;

import sigbar.excepciones.InventarioInsuficienteException;
import sigbar.excepciones.OperacionInvalidaException;
import sigbar.excepciones.PermisoDenegadoException;
import sigbar.modelo.BaseDatos;
import sigbar.modelo.Comanda;
import sigbar.modelo.Estacion;
import sigbar.modelo.ItemPedido;
import sigbar.modelo.LineaComanda;
import sigbar.modelo.LineaVenta;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Mesa;
import sigbar.modelo.Modulo;
import sigbar.modelo.Producto;
import sigbar.modelo.Usuario;
import sigbar.modelo.Venta;

import java.util.ArrayList;
import java.util.List;

/** Pedidos por mesa, comandas y cobro (RF-02, RF-03 y RF-04). */
public class PedidoServicio {
    private final BaseDatos bd;
    private final InventarioServicio inventario;

    public PedidoServicio(BaseDatos bd, InventarioServicio inventario) {
        this.bd = bd;
        this.inventario = inventario;
    }

    /** Agrega una unidad del producto a la cuenta, si hay existencias para prepararlo. */
    public void agregarProducto(Usuario actor, String mesaNombre, String productoId) {
        Permisos.exigir(actor, Modulo.VENTAS);
        Mesa mesa = bd.mesa(mesaNombre);
        Producto producto = bd.producto(productoId);
        int pendiente = mesa.cantidadPendiente(productoId);
        if (!inventario.hayDisponibilidad(productoId, pendiente + 1)) {
            throw new InventarioInsuficienteException(
                    "Inventario insuficiente para " + producto.getNombre() + ".");
        }
        mesa.agregar(productoId);
    }

    public void quitarItem(Usuario actor, String mesaNombre, int indice) {
        Permisos.exigir(actor, Modulo.VENTAS);
        bd.mesa(mesaNombre).quitar(indice);
    }

    /**
     * Envía a barra y cocina lo pendiente de la cuenta. Descuenta el inventario según
     * las recetas y crea una comanda por estación.
     */
    public List<Comanda> enviarComanda(Usuario actor, String mesaNombre) {
        Permisos.exigir(actor, Modulo.VENTAS);
        Mesa mesa = bd.mesa(mesaNombre);
        List<ItemPedido> pendientes = mesa.pendientes();
        if (pendientes.isEmpty()) {
            throw new OperacionInvalidaException("No hay productos pendientes por enviar.");
        }
        inventario.validarYDescontar(pendientes);

        List<Comanda> creadas = new ArrayList<>();
        for (Estacion estacion : Estacion.values()) {
            List<LineaComanda> lineas = new ArrayList<>();
            for (ItemPedido it : pendientes) {
                if (bd.producto(it.getProductoId()).getEstacion() == estacion) {
                    lineas.add(new LineaComanda(it.getProductoId(), it.getCantidad()));
                }
            }
            if (!lineas.isEmpty()) {
                Comanda comanda = new Comanda(bd.siguienteComanda(), mesaNombre, estacion, lineas);
                bd.agregarComanda(comanda);
                creadas.add(comanda);
            }
        }
        pendientes.forEach(ItemPedido::marcarEnviado);
        return creadas;
    }

    public void marcarListaComanda(Usuario actor, int comandaId) {
        Permisos.exigir(actor, Modulo.VENTAS);
        bd.comanda(comandaId).marcarLista();
    }

    public List<Comanda> comandasPendientes() {
        return bd.comandas().stream().filter(c -> !c.isLista()).toList();
    }

    /**
     * Verifica que la cuenta se pueda cobrar: el rol debe poder cobrar, la cuenta no debe
     * estar vacía y todo debe haberse enviado a barra o cocina. La interfaz lo llama antes
     * de pedir el medio de pago.
     */
    public void validarCobro(Usuario actor, String mesaNombre) {
        Permisos.exigir(actor, Modulo.VENTAS);
        if (!actor.puedeCobrar()) {
            throw new PermisoDenegadoException(
                    "El rol " + actor.rol().etiqueta() + " no puede cobrar cuentas.");
        }
        Mesa mesa = bd.mesa(mesaNombre);
        if (mesa.getItems().isEmpty()) {
            throw new OperacionInvalidaException("La cuenta no tiene productos.");
        }
        if (mesa.hayPendientes()) {
            throw new OperacionInvalidaException(
                    "Hay productos sin enviar a barra o cocina. Envíe la comanda antes de cobrar.");
        }
    }

    /** Cobra la cuenta y la deja libre. Solo pueden hacerlo los roles autorizados a cobrar. */
    public Venta cobrar(Usuario actor, String mesaNombre, MedioPago medio) {
        validarCobro(actor, mesaNombre);
        Mesa mesa = bd.mesa(mesaNombre);
        Venta venta = construirVenta(mesaNombre, mesa.getItems(), medio, actor.getNombre());
        bd.agregarVenta(venta);
        mesa.limpiar();
        return venta;
    }

    /** Registra una venta ya consumida (datos de demostración): descuenta y registra. */
    public Venta registrarVentaDirecta(String mesa, List<ItemPedido> items, MedioPago medio,
                                       String usuario) {
        inventario.validarYDescontar(items);
        Venta venta = construirVenta(mesa, items, medio, usuario);
        bd.agregarVenta(venta);
        return venta;
    }

    public long totalMesa(String mesaNombre) {
        long total = 0;
        for (ItemPedido it : bd.mesa(mesaNombre).getItems()) {
            total += bd.producto(it.getProductoId()).getPrecio() * it.getCantidad();
        }
        return total;
    }

    private Venta construirVenta(String mesa, List<ItemPedido> items, MedioPago medio,
                                 String usuario) {
        long total = 0;
        long costo = 0;
        List<LineaVenta> lineas = new ArrayList<>();
        for (ItemPedido it : items) {
            Producto p = bd.producto(it.getProductoId());
            total += p.getPrecio() * it.getCantidad();
            costo += inventario.costoProducto(p.getId()) * it.getCantidad();
            lineas.add(new LineaVenta(p.getId(), it.getCantidad()));
        }
        return new Venta(bd.siguienteVenta(), mesa, lineas, total, costo, medio, usuario);
    }
}
