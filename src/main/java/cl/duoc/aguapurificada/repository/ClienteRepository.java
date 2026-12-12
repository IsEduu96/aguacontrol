package cl.duoc.aguapurificada.repository;

import cl.duoc.aguapurificada.dao.ClienteDAO;
import cl.duoc.aguapurificada.dao.ClienteJdbcDAO;
import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.Cliente;

import java.util.List;


public class ClienteRepository {

    private final ClienteDAO dao;

    public ClienteRepository() {
        this(new ClienteJdbcDAO());
    }

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public List<Cliente> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void guardar(Cliente cliente) throws PersistenciaException {
        if (cliente.getId() == 0) {
            dao.insertar(cliente);
        } else {
            dao.actualizar(cliente);
        }
    }

    public void eliminar(Cliente cliente) throws PersistenciaException {
        dao.eliminar(cliente.getId());
    }
}