package cl.duoc.aguapurificada.dao;

import cl.duoc.aguapurificada.model.ProductoStock;
import java.util.List;

public interface StockDAO {
    List<ProductoStock> obtenerTodos() throws PersistenciaException;
    void insertar(ProductoStock producto) throws PersistenciaException;
    void actualizar(ProductoStock producto) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}





