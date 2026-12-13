package sigbar.modelo;

/**
 * Fábrica de usuarios (patrón Factory Method simplificado): centraliza la
 * creación de la subclase correcta según el rol solicitado.
 */
public final class FabricaUsuarios {

    private FabricaUsuarios() {
    }

    public static Usuario crear(String id, String nombre, Rol rol, String pin) {
        return switch (rol) {
            case ADMINISTRADOR -> new Administrador(id, nombre, pin);
            case MESERO -> new Mesero(id, nombre, pin);
            case CAJERO -> new Cajero(id, nombre, pin);
        };
    }
}
