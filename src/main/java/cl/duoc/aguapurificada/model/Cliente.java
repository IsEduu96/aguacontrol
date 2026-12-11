package cl.duoc.aguapurificada.model;

/**
 * Entidad relacionada: un cliente puede tener muchos pedidos.
 */
public class Cliente {

    private int id;
    private String nombre;
    private String rut;
    private String telefono;
    private String direccion;

    public Cliente(int id, String nombre, String rut, String telefono, String direccion) {
        this.id = id;
        setNombre(nombre);
        setRut(rut);
        setTelefono(telefono);
        setDireccion(direccion);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Nombre: es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("\\d{7,8}-[\\dkK]")) {
            throw new IllegalArgumentException("RUT: usa el formato 12345678-9, sin puntos.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("9\\d{8}")) {
            throw new IllegalArgumentException("Teléfono: deben ser 9 dígitos y empezar con 9.");
        }
        this.telefono = telefono.trim();
    }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("Dirección: es obligatoria.");
        }
        this.direccion = direccion.trim();
    }

    /** Así se muestra el cliente dentro del ComboBox del formulario de pedidos. */
    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
