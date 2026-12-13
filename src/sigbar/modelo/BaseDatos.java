package sigbar.modelo;

import sigbar.excepciones.OperacionInvalidaException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contenedor de todos los datos del sistema. Es lo único que se guarda en el
 * archivo local. Las colecciones se exponen solo de lectura; los cambios se
 * hacen mediante los métodos agregar...
 */
public class BaseDatos implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Insumo> insumos = new LinkedHashMap<>();
    private final Map<String, Producto> productos = new LinkedHashMap<>();
    private final Map<String, Proveedor> proveedores = new LinkedHashMap<>();
    private final Map<String, Mesa> mesas = new LinkedHashMap<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Comanda> comandas = new ArrayList<>();
    private final List<Venta> ventas = new ArrayList<>();
    private final List<Merma> mermas = new ArrayList<>();
    private final List<OrdenCompra> ordenes = new ArrayList<>();
    private final List<CierreCaja> cierres = new ArrayList<>();
    private int secVenta;
    private int secOrden;
    private int secComanda;

    // ---------- Altas ----------
    public void agregarInsumo(Insumo i) {
        insumos.put(i.getId(), i);
    }

    public void agregarProducto(Producto p) {
        productos.put(p.getId(), p);
    }

    public void agregarProveedor(Proveedor p) {
        proveedores.put(p.id(), p);
    }

    public void agregarMesa(Mesa m) {
        mesas.put(m.getNombre(), m);
    }

    public void agregarUsuario(Usuario u) {
        usuarios.add(u);
    }

    public void agregarComanda(Comanda c) {
        comandas.add(c);
    }

    public void agregarVenta(Venta v) {
        ventas.add(v);
    }

    public void agregarMerma(Merma m) {
        mermas.add(m);
    }

    public void agregarOrden(OrdenCompra o) {
        ordenes.add(o);
    }

    public void agregarCierre(CierreCaja c) {
        cierres.add(c);
    }

    // ---------- Consecutivos ----------
    public int siguienteVenta() {
        return ++secVenta;
    }

    public int siguienteOrden() {
        return ++secOrden;
    }

    public int siguienteComanda() {
        return ++secComanda;
    }

    public String siguienteIdUsuario() {
        return "u" + (usuarios.size() + 1);
    }

    // ---------- Búsquedas ----------
    public Insumo insumo(String id) {
        return buscar(insumos, id, "Insumo");
    }

    public Producto producto(String id) {
        return buscar(productos, id, "Producto");
    }

    public Proveedor proveedor(String id) {
        return buscar(proveedores, id, "Proveedor");
    }

    public Mesa mesa(String nombre) {
        return buscar(mesas, nombre, "Mesa");
    }

    public OrdenCompra orden(int id) {
        return ordenes.stream().filter(o -> o.getId() == id).findFirst()
                .orElseThrow(() -> new OperacionInvalidaException("No existe la orden " + id));
    }

    public Comanda comanda(int id) {
        return comandas.stream().filter(c -> c.getId() == id).findFirst()
                .orElseThrow(() -> new OperacionInvalidaException("No existe la comanda " + id));
    }

    public Optional<Usuario> buscarUsuario(String id) {
        return usuarios.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    private static <T> T buscar(Map<String, T> mapa, String id, String tipo) {
        T valor = mapa.get(id);
        if (valor == null) {
            throw new OperacionInvalidaException(tipo + " inexistente: " + id);
        }
        return valor;
    }

    // ---------- Consultas (solo lectura) ----------
    public Collection<Insumo> insumos() {
        return Collections.unmodifiableCollection(insumos.values());
    }

    public Collection<Producto> productos() {
        return Collections.unmodifiableCollection(productos.values());
    }

    public Collection<Proveedor> proveedores() {
        return Collections.unmodifiableCollection(proveedores.values());
    }

    public Collection<Mesa> mesas() {
        return Collections.unmodifiableCollection(mesas.values());
    }

    public List<Usuario> usuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    public List<Comanda> comandas() {
        return Collections.unmodifiableList(comandas);
    }

    public List<Venta> ventas() {
        return Collections.unmodifiableList(ventas);
    }

    public List<Merma> mermas() {
        return Collections.unmodifiableList(mermas);
    }

    public List<OrdenCompra> ordenes() {
        return Collections.unmodifiableList(ordenes);
    }

    public List<CierreCaja> cierres() {
        return Collections.unmodifiableList(cierres);
    }
}
