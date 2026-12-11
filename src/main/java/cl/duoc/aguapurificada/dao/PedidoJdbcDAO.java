package cl.duoc.aguapurificada.dao;

import cl.duoc.aguapurificada.conexion.ConexionBD;
import cl.duoc.aguapurificada.model.Cliente;
import cl.duoc.aguapurificada.model.EstadoPedido;
import cl.duoc.aguapurificada.model.Pedido;
import cl.duoc.aguapurificada.model.PedidoBidon;
import cl.duoc.aguapurificada.model.PedidoDispensador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoJdbcDAO implements PedidoDAO {

    private static final String TIPO_BIDON = "BIDON";
    private static final String TIPO_DISPENSADOR = "DISPENSADOR";

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        // JOIN: trae cada pedido junto con los datos de su cliente.
        String sql = "SELECT p.*, c.nombre, c.rut, c.telefono, c.direccion "
                + "FROM pedido p JOIN cliente c ON p.id_cliente = c.id "
                + "ORDER BY p.id";
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("rut"),
                        rs.getString("telefono"),
                        rs.getString("direccion"));

                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                int cantidad = rs.getInt("cantidad");
                EstadoPedido estado = EstadoPedido.desdeEtiqueta(rs.getString("estado"));
                String tipo = rs.getString("tipo");

                Pedido pedido;
                if (TIPO_BIDON.equals(tipo)) {
                    pedido = new PedidoBidon(id, codigo, cliente, cantidad, estado,
                            rs.getInt("litros"), rs.getString("material"));
                } else if (TIPO_DISPENSADOR.equals(tipo)) {
                    pedido = new PedidoDispensador(id, codigo, cliente, cantidad, estado,
                            rs.getString("tamano"), rs.getString("funcion"));
                } else {
                    throw new PersistenciaException("Tipo de pedido desconocido en la BD: " + tipo);
                }
                pedidos.add(pedido);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar pedidos.", e);
        }
        return pedidos;


    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        String sql = "INSERT INTO pedido (codigo, tipo, id_cliente, cantidad, estado, "
                + "litros, material, tamano, funcion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, tipoDe(pedido));
            ps.setInt(3, pedido.getCliente().getId());
            ps.setInt(4, pedido.getCantidad());
            ps.setString(5, pedido.getEstado().getEtiqueta());
            completarDatosPropios(ps, pedido, 6);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // UNIQUE de la columna codigo
                throw new PersistenciaException("Ya existe un pedido con el código " + pedido.getCodigo() + ".", e);
            }
            throw new PersistenciaException("Error al insertar pedido.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        // El código NO se actualiza: no es editable.
        String sql = "UPDATE pedido SET id_cliente = ?, cantidad = ?, estado = ?, "
                + "litros = ?, material = ?, tamano = ?, funcion = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pedido.getCliente().getId());
            ps.setInt(2, pedido.getCantidad());
            ps.setString(3, pedido.getEstado().getEtiqueta());
            completarDatosPropios(ps, pedido, 4);
            ps.setInt(8, pedido.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El pedido que intentas actualizar no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar pedido.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM pedido WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El pedido que intentas eliminar no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar pedido.", e);
        }
    }

    // ------------------------------------------------------------ apoyo

    private String tipoDe(Pedido pedido) throws PersistenciaException {
        if (pedido instanceof PedidoBidon) {
            return TIPO_BIDON;
        }
        if (pedido instanceof PedidoDispensador) {
            return TIPO_DISPENSADOR;
        }
        throw new PersistenciaException("Tipo de pedido desconocido.");
    }

    private void completarDatosPropios(PreparedStatement ps, Pedido pedido, int desde) throws SQLException {
        if (pedido instanceof PedidoBidon bidon) {
            ps.setInt(desde, bidon.getLitros());
            ps.setString(desde + 1, bidon.getMaterial());
            ps.setNull(desde + 2, Types.VARCHAR);
            ps.setNull(desde + 3, Types.VARCHAR);
        } else if (pedido instanceof PedidoDispensador dispensador) {
            ps.setNull(desde, Types.INTEGER);
            ps.setNull(desde + 1, Types.VARCHAR);
            ps.setString(desde + 2, dispensador.getTamano());
            ps.setString(desde + 3, dispensador.getFuncion());
        }
    }
}