package cl.duoc.aguapurificada.dao;

import cl.duoc.aguapurificada.conexion.ConexionBD;
import cl.duoc.aguapurificada.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT * FROM cliente ORDER BY id";
        ArrayList<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("rut"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar clientes.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (nombre, rut, telefono, direccion) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getRut());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // RUT repetido: clave UNIQUE en MySQL
                throw new PersistenciaException("Ya existe un cliente con ese RUT.", e);
            }
            throw new PersistenciaException("Error al insertar cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre = ?, rut = ?, telefono = ?, direccion = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getRut());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El cliente que intentas actualizar no existe.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe otro cliente con ese RUT.", e);
            }
            throw new PersistenciaException("Error al actualizar cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El cliente que intentas eliminar no existe.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) { // clave foránea: el cliente tiene pedidos
                throw new PersistenciaException("No puedes eliminar este cliente porque tiene pedidos registrados.", e);
            }
            throw new PersistenciaException("Error al eliminar cliente.", e);
        }
    }
}

