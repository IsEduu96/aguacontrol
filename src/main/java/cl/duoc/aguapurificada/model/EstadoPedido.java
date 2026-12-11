package cl.duoc.aguapurificada.model;

/**
 * Lista cerrada de estados, en orden. Todo pedido parte en RECIBIDO.
 */
public enum EstadoPedido {
    RECIBIDO("Recibido"),
    EN_PREPARACION("En preparación"),
    EN_RUTA("En ruta"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Devuelve el estado que sigue; ENTREGADO no tiene siguiente. */
    public EstadoPedido siguiente() {
        EstadoPedido[] estados = values();
        int posicion = ordinal();
        if (posicion == estados.length - 1) {
            return this;
        }
        return estados[posicion + 1];
    }

    /** Convierte el texto guardado en MySQL al enum. */
    public static EstadoPedido desdeEtiqueta(String etiqueta) {
        for (EstadoPedido estado : values()) {
            if (estado.etiqueta.equals(etiqueta)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
