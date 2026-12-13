package sigbar.modelo;

import java.io.Serializable;
import java.util.List;

/** Orden de preparación enviada a una estación (barra o cocina). */
public class Comanda implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String mesa;
    private final Estacion estacion;
    private final List<LineaComanda> lineas;
    private boolean lista;

    public Comanda(int id, String mesa, Estacion estacion, List<LineaComanda> lineas) {
        this.id = id;
        this.mesa = mesa;
        this.estacion = estacion;
        this.lineas = List.copyOf(lineas);
    }

    public void marcarLista() {
        lista = true;
    }

    public int getId() {
        return id;
    }

    public String getMesa() {
        return mesa;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public List<LineaComanda> getLineas() {
        return lineas;
    }

    public boolean isLista() {
        return lista;
    }
}
