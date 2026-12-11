package cl.duoc.aguapurificada.model;

// Clase con encapsulamiento, getters/setters y operaciones matematicas sencillas.
public class ProductoStock {
    private int id;
    private String producto;
    private int cantidad;
    private int precioUnitario;

    public ProductoStock(int id, String producto, int cantidad) {
        this(id, producto, cantidad, precioSegunProducto(producto));
    }

    public ProductoStock(int id, String producto, int cantidad, int precioUnitario) {
        this.id = id;
        this.producto = producto;
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.cantidad = cantidad;
    }
    public int getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(int precioUnitario) {
        if (precioUnitario < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.precioUnitario = precioUnitario;
    }

    // Multiplicacion: dinero representado por las unidades disponibles.
    public long getValorTotal() {
        return (long) cantidad * precioUnitario;
    }

    // Precios fijos del ejercicio. No se ingresan manualmente.
    public static int precioSegunProducto(String nombre) {
        if ("Dispensador pequeño".equals(nombre)) return 7000;
        if ("Dispensador grande".equals(nombre)) return 10000;
        if ("Máquina frío/calor".equals(nombre)) return 70000;
        if ("Bidón de 20 litros".equals(nombre)) return 4000;
        if ("Bidón de 10 litros".equals(nombre)) return 2500;
        throw new IllegalArgumentException("Producto desconocido: " + nombre);
    }

    // Suma y resta: inventario.
    public void agregarUnidades(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("Debes agregar al menos una unidad.");
        }
        setCantidad(cantidad + unidades);
    }

    public void retirarUnidades(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("Debes retirar al menos una unidad.");
        }
        if (unidades > cantidad) {
            throw new IllegalArgumentException("No hay suficientes unidades en stock.");
        }
        setCantidad(cantidad - unidades);
    }
}
