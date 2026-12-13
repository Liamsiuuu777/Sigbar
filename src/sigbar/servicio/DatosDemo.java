package sigbar.servicio;

import sigbar.modelo.BaseDatos;
import sigbar.modelo.Estacion;
import sigbar.modelo.FabricaUsuarios;
import sigbar.modelo.IngredienteReceta;
import sigbar.modelo.Insumo;
import sigbar.modelo.ItemPedido;
import sigbar.modelo.MedioPago;
import sigbar.modelo.Mesa;
import sigbar.modelo.Producto;
import sigbar.modelo.Proveedor;
import sigbar.modelo.Rol;
import sigbar.modelo.Unidad;

import java.util.List;

/** Datos de demostración: los mismos del prototipo web de la Actividad 4. */
public final class DatosDemo {

    private DatosDemo() {
    }

    public static BaseDatos crear() {
        BaseDatos bd = new BaseDatos();

        bd.agregarProveedor(new Proveedor("p1", "Licores del Valle", "604 555 0101"));
        bd.agregarProveedor(new Proveedor("p2", "Distribuidora Central", "604 555 0102"));
        bd.agregarProveedor(new Proveedor("p3", "Plaza de Mercado Mayorista", "604 555 0103"));
        bd.agregarProveedor(new Proveedor("p4", "Carnes y Panes S.A.S.", "604 555 0104"));

        bd.agregarInsumo(new Insumo("ron", "Ron añejo", Unidad.ML, 3000, 1000, 55, "p1"));
        bd.agregarInsumo(new Insumo("vodka", "Vodka", Unidad.ML, 2500, 1000, 50, "p1"));
        bd.agregarInsumo(new Insumo("ginebra", "Ginebra", Unidad.ML, 1800, 800, 70, "p1"));
        bd.agregarInsumo(new Insumo("cerveza", "Cerveza (botella)", Unidad.UND, 48, 24, 2200, "p2"));
        bd.agregarInsumo(new Insumo("limon", "Limón", Unidad.UND, 40, 20, 300, "p3"));
        bd.agregarInsumo(new Insumo("azucar", "Azúcar", Unidad.G, 2000, 500, 4, "p3"));
        bd.agregarInsumo(new Insumo("menta", "Menta", Unidad.G, 150, 60, 30, "p3"));
        bd.agregarInsumo(new Insumo("tonica", "Agua tónica", Unidad.ML, 6000, 2000, 6, "p2"));
        bd.agregarInsumo(new Insumo("carne", "Carne de hamburguesa", Unidad.UND, 30, 12, 4500, "p4"));
        bd.agregarInsumo(new Insumo("pan", "Pan de hamburguesa", Unidad.UND, 30, 12, 1200, "p4"));
        bd.agregarInsumo(new Insumo("papa", "Papa", Unidad.G, 8000, 3000, 4, "p3"));
        bd.agregarInsumo(new Insumo("queso", "Queso", Unidad.G, 1500, 500, 25, "p4"));

        bd.agregarProducto(new Producto("mojito", "Mojito", Estacion.BARRA, 24000, List.of(
                new IngredienteReceta("ron", 60), new IngredienteReceta("limon", 1),
                new IngredienteReceta("azucar", 15), new IngredienteReceta("menta", 8),
                new IngredienteReceta("tonica", 60))));
        bd.agregarProducto(new Producto("ginton", "Gin tonic", Estacion.BARRA, 26000, List.of(
                new IngredienteReceta("ginebra", 60), new IngredienteReceta("tonica", 150),
                new IngredienteReceta("limon", 1))));
        bd.agregarProducto(new Producto("vodlim", "Vodka limón", Estacion.BARRA, 22000, List.of(
                new IngredienteReceta("vodka", 60), new IngredienteReceta("limon", 1),
                new IngredienteReceta("azucar", 10))));
        bd.agregarProducto(new Producto("cuba", "Cuba libre", Estacion.BARRA, 20000, List.of(
                new IngredienteReceta("ron", 60), new IngredienteReceta("limon", 1),
                new IngredienteReceta("tonica", 120))));
        bd.agregarProducto(new Producto("cerv", "Cerveza", Estacion.BARRA, 9000, List.of(
                new IngredienteReceta("cerveza", 1))));
        bd.agregarProducto(new Producto("hamb", "Hamburguesa", Estacion.COCINA, 28000, List.of(
                new IngredienteReceta("carne", 1), new IngredienteReceta("pan", 1),
                new IngredienteReceta("queso", 30))));
        bd.agregarProducto(new Producto("papas", "Papas fritas", Estacion.COCINA, 12000, List.of(
                new IngredienteReceta("papa", 250))));

        for (int i = 1; i <= 8; i++) {
            bd.agregarMesa(new Mesa("Mesa " + i));
        }
        bd.agregarMesa(new Mesa("Barra"));

        bd.agregarUsuario(FabricaUsuarios.crear("u1", "Liam", Rol.ADMINISTRADOR, "1234"));
        bd.agregarUsuario(FabricaUsuarios.crear("u2", "Carlos", Rol.MESERO, "1234"));
        bd.agregarUsuario(FabricaUsuarios.crear("u3", "Laura", Rol.CAJERO, "1234"));

        cargarVentasHistoricas(bd);
        return bd;
    }

    /** Ocho ventas de ejemplo; descuentan el inventario como una venta real. */
    private static void cargarVentasHistoricas(BaseDatos bd) {
        InventarioServicio inventario = new InventarioServicio(bd);
        PedidoServicio pedidos = new PedidoServicio(bd, inventario);
        Object[][] ventas = {
            {"mojito", 3, MedioPago.TARJETA}, {"cerv", 6, MedioPago.EFECTIVO},
            {"hamb", 2, MedioPago.EFECTIVO}, {"ginton", 2, MedioPago.TRANSFERENCIA},
            {"papas", 2, MedioPago.EFECTIVO}, {"cuba", 4, MedioPago.TARJETA},
            {"hamb", 1, MedioPago.TARJETA}, {"mojito", 2, MedioPago.EFECTIVO}
        };
        for (Object[] v : ventas) {
            List<ItemPedido> items = List.of(new ItemPedido((String) v[0], (Integer) v[1]));
            pedidos.registrarVentaDirecta("Mesa 1", items, (MedioPago) v[2], "Carlos");
        }
    }
}
