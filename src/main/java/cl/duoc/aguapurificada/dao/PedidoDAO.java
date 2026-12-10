package cl.duoc.aguapurificada.dao;

import cl.duoc.aguapurificada.model.Pedido;
import java.util.List;

public interface PedidoDAO {
    List<Pedido> obtenerTodos() throws PersistenciaException;
    void insertar(Pedido pedido) throws PersistenciaException;
    void actualizar(Pedido pedido) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}