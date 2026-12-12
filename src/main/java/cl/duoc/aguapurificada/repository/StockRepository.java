package cl.duoc.aguapurificada.repository;

import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.dao.StockDAO;
import cl.duoc.aguapurificada.dao.StockJdbcDAO;
import cl.duoc.aguapurificada.model.ProductoStock;

import java.util.List;

public class StockRepository {

    private final StockDAO dao;

    public StockRepository() {
        this(new StockJdbcDAO());
    }

    public StockRepository(StockDAO dao) {
        this.dao = dao;
    }

    public List<ProductoStock> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public ProductoStock buscarPorNombre(String nombre) throws PersistenciaException {
        for (ProductoStock producto : dao.obtenerTodos()) {
            if (producto.getProducto().equals(nombre)) {
                return producto;
            }
        }
        return null;
    }

    public void registrarMovimiento(String nombre, int unidades, boolean agregar) throws PersistenciaException {
        ProductoStock existente = buscarPorNombre(nombre);
        if (agregar) {
            if (existente == null) {
                dao.insertar(new ProductoStock(0, nombre, unidades));
            } else {
                existente.agregarUnidades(unidades);
                dao.actualizar(existente);
            }
        } else {
            if (existente == null) {
                throw new IllegalArgumentException("No puedes retirar: ese producto todavía no está registrado.");
            }
            existente.retirarUnidades(unidades);
            dao.actualizar(existente);
        }
    }

    public void actualizarCantidad(ProductoStock producto, int nuevaCantidad) throws PersistenciaException {
        producto.setCantidad(nuevaCantidad);
        dao.actualizar(producto);
    }

    public void eliminar(ProductoStock producto) throws PersistenciaException {
        dao.eliminar(producto.getId());
    }
}