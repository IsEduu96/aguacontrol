package cl.duoc.aguapurificada.dao;

import cl.duoc.aguapurificada.conexion.ConexionBD;
import cl.duoc.aguapurificada.model.ProductoStock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockJdbcDAO implements StockDAO {

    @Override
    public List<ProductoStock> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT * FROM stock ORDER BY id";
        ArrayList<ProductoStock> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProductoStock producto = new ProductoStock(
                        rs.getInt("id"),
                        rs.getString("producto"),
                        rs.getInt("cantidad"),
                        rs.getInt("precio_unitario")
                );
                productos.add(producto);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el stock.", e);
        }
        return productos;
    }

    @Override
    public void insertar(ProductoStock producto) throws PersistenciaException {
        String sql = "INSERT INTO stock (producto, cantidad, precio_unitario) VALUES (?, ?, ?)";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, producto.getProducto());
            ps.setInt(2, producto.getCantidad());
            ps.setInt(3, producto.getPrecioUnitario());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al agregar producto al stock.", e);
        }
    }

    @Override
    public void actualizar(ProductoStock producto) throws PersistenciaException {
        String sql = "UPDATE stock SET producto = ?, cantidad = ?, precio_unitario = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, producto.getProducto());
            ps.setInt(2, producto.getCantidad());
            ps.setInt(3, producto.getPrecioUnitario());
            ps.setInt(4, producto.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El producto que intentas actualizar no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar stock.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM stock WHERE id = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El producto que intentas eliminar no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar stock.", e);
        }
    }
}