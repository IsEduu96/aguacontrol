package cl.duoc.aguapurificada.repository;

import cl.duoc.aguapurificada.dao.PedidoDAO;
import cl.duoc.aguapurificada.dao.PedidoJdbcDAO;
import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.EstadoPedido;
import cl.duoc.aguapurificada.model.Pedido;

import java.util.ArrayList;
import java.util.List;

public class PedidoRepository {

    private final PedidoDAO dao;
    private List<Pedido> pedidos = new ArrayList<>();

    public PedidoRepository() {
        this(new PedidoJdbcDAO());
    }

    public PedidoRepository(PedidoDAO dao) {
        this.dao = dao;
    }

    public List<Pedido> listar() throws PersistenciaException {
        pedidos = dao.obtenerTodos();
        return pedidos;
    }

    public void guardar(Pedido pedido) throws PersistenciaException {
        if (pedido.getId() == 0) {
            if (existeCodigo(pedido.getCodigo())) {
                throw new IllegalArgumentException("Código: ya existe un pedido con el código "
                        + pedido.getCodigo() + ".");
            }
            dao.insertar(pedido);
        } else {
            dao.actualizar(pedido);
        }
    }

    public void eliminar(Pedido pedido) throws PersistenciaException {
        dao.eliminar(pedido.getId());
    }

    public boolean existeCodigo(String codigo) throws PersistenciaException {
        for (Pedido pedido : listar()) {
            if (pedido.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return true;
            }
        }
        return false;
    }

    public String sugerirCodigo(String prefijo) throws PersistenciaException {
        int mayor = 0;
        for (Pedido pedido : listar()) {
            if (pedido.getCodigo().startsWith(prefijo + "-")) {
                int numero = Integer.parseInt(pedido.getCodigo().substring(3));
                if (numero > mayor) {
                    mayor = numero;
                }
            }
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    // ------------------------------------------------------------ búsqueda (sobrecarga)

    public List<Pedido> buscar(String texto) {
        return buscar(texto, null);
    }

    public List<Pedido> buscar(String texto, String tipo) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            boolean coincideTexto = filtro.isEmpty()
                    || pedido.getCodigo().toLowerCase().contains(filtro)
                    || pedido.getCliente().getNombre().toLowerCase().contains(filtro)
                    || pedido.getCliente().getRut().toLowerCase().contains(filtro);
            boolean coincideTipo = (tipo == null) || pedido.getTipo().equals(tipo);
            if (coincideTexto && coincideTipo) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------ indicadores (I4)

    public int contar(List<Pedido> lista) {
        return lista.size();
    }

    public long sumarTotales(List<Pedido> lista) {
        long suma = 0;
        for (Pedido pedido : lista) {
            suma += pedido.calcularTotal();
        }
        return suma;
    }

    public void avanzarEstado(Pedido pedido) throws PersistenciaException {
        if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new IllegalArgumentException("El pedido ya está entregado.");
        }
        pedido.setEstado(pedido.getEstado().siguiente());
        dao.actualizar(pedido);
    }
}