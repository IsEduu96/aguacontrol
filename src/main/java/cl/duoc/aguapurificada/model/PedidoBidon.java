package cl.duoc.aguapurificada.model;

/**
 * Pedido de bidones de agua.
 * Precio por bidón: 10 L $2.500, 20 L $4.000.
 * Si el bidón es PET (no retornable) se suma $1.000 por el envase nuevo.
 */
public class PedidoBidon extends Pedido implements Retornable {

    public static final String TIPO = "Pedido de bidones";
    public static final String PET = "PET";
    public static final String POLICARBONATO = "Policarbonato";

    private int litros;
    private String material;

    public PedidoBidon(String codigo, Cliente cliente, int cantidad, int litros, String material) {
        super(codigo, cliente, cantidad);
        setLitros(litros);
        setMaterial(material);
    }

    public PedidoBidon(int id, String codigo, Cliente cliente, int cantidad, EstadoPedido estado,
                       int litros, String material) {
        super(id, codigo, cliente, cantidad, estado);
        setLitros(litros);
        setMaterial(material);
    }

    public int getLitros() {
        return litros;
    }

    public void setLitros(int litros) {
        if (litros != 10 && litros != 20) {
            throw new IllegalArgumentException("Litros: solo se permite 10 o 20.");
        }
        this.litros = litros;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (!PET.equals(material) && !POLICARBONATO.equals(material)) {
            throw new IllegalArgumentException("Material: elige PET o Policarbonato.");
        }
        this.material = material;
    }

    @Override
    public boolean esRetornable() {
        return POLICARBONATO.equals(material);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return "BD";
    }

    @Override
    public int calcularPrecioUnitario() {
        int precio = (litros == 20) ? 4000 : 2500;
        if (!esRetornable()) {
            precio += RECARGO_ENVASE;
        }
        return precio;
    }

    @Override
    public String getDetalle() {
        return "Bidón " + litros + " L " + material;
    }
}
