package cl.duoc.aguapurificada.model;

/**
 * Elemento principal del negocio. Es abstracta: nunca se crea un "Pedido" a secas,
 * siempre un PedidoBidon o un PedidoDispensador.
 */
public abstract class Pedido {

    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 20;

    private int id;
    private String codigo;
    private Cliente cliente;
    private int cantidad;
    private EstadoPedido estado;

    /** Constructor para un pedido nuevo: parte siempre en RECIBIDO y sin id. */
    protected Pedido(String codigo, Cliente cliente, int cantidad) {
        this(0, codigo, cliente, cantidad, EstadoPedido.RECIBIDO);
    }

    /** Constructor sobrecargado: se usa al leer un pedido ya guardado en MySQL. */
    protected Pedido(int id, String codigo, Cliente cliente, int cantidad, EstadoPedido estado) {
        this.id = id;
        setCodigo(codigo);
        setCliente(cliente);
        setCantidad(cantidad);
        setEstado(estado);
    }

    // ------------------------------------------------ métodos abstractos (polimorfismo)

    /** "Pedido de bidones" o "Pedido de dispensador". */
    public abstract String getTipo();

    /** Prefijo del código: "BD" o "DP". */
    public abstract String getPrefijoCodigo();

    /** Precio de UNA unidad: cada tipo lo calcula con su propia regla. */
    public abstract int calcularPrecioUnitario();

    /** Descripción corta del producto, por ejemplo "Bidón 20 L Policarbonato". */
    public abstract String getDetalle();

    // ------------------------------------------------ método común

    /** Valor calculado: precio unitario × cantidad. */
    public long calcularTotal() {
        return (long) calcularPrecioUnitario() * cantidad;
    }

    // ------------------------------------------------ getters y setters con validación

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** El código no se cambia después de creado, por eso el setter es privado. */
    private void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código: es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches(getPrefijoCodigo() + "-\\d{4}")) {
            throw new IllegalArgumentException("Código: debe tener el formato "
                    + getPrefijoCodigo() + "-0000 (por ejemplo " + getPrefijoCodigo() + "-0001).");
        }
        this.codigo = limpio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: selecciona un cliente.");
        }
        this.cliente = cliente;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("Cantidad: debe estar entre "
                    + CANTIDAD_MINIMA + " y " + CANTIDAD_MAXIMA + ".");
        }
        this.cantidad = cantidad;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Estado: es obligatorio.");
        }
        this.estado = estado;
    }
}
