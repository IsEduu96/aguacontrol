package cl.duoc.aguapurificada.model;

/**
 * Pedido de dispensadores.
 * Natural: pequeño $7.000, grande $10.000. Frío/Calor: máquina eléctrica $70.000.
 */
public class PedidoDispensador extends Pedido {

    public static final String TIPO = "Pedido de dispensador";
    public static final String PEQUENO = "Pequeño";
    public static final String GRANDE = "Grande";
    public static final String NATURAL = "Natural";
    public static final String FRIO_CALOR = "Frío/Calor";

    private String tamano;
    private String funcion;

    public PedidoDispensador(String codigo, Cliente cliente, int cantidad, String tamano, String funcion) {
        super(codigo, cliente, cantidad);
        setTamano(tamano);
        setFuncion(funcion);
    }

    public PedidoDispensador(int id, String codigo, Cliente cliente, int cantidad, EstadoPedido estado,
                             String tamano, String funcion) {
        super(id, codigo, cliente, cantidad, estado);
        setTamano(tamano);
        setFuncion(funcion);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (!PEQUENO.equals(tamano) && !GRANDE.equals(tamano)) {
            throw new IllegalArgumentException("Tamaño: elige Pequeño o Grande.");
        }
        this.tamano = tamano;
    }

    public String getFuncion() {
        return funcion;
    }

    public void setFuncion(String funcion) {
        if (!NATURAL.equals(funcion) && !FRIO_CALOR.equals(funcion)) {
            throw new IllegalArgumentException("Función: elige Natural o Frío/Calor.");
        }
        this.funcion = funcion;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return "DP";
    }

    @Override
    public int calcularPrecioUnitario() {
        if (FRIO_CALOR.equals(funcion)) {
            return 70000;
        }
        return PEQUENO.equals(tamano) ? 7000 : 10000;
    }

    @Override
    public String getDetalle() {
        return "Dispensador " + tamano.toLowerCase() + " " + funcion.toLowerCase();
    }
}
