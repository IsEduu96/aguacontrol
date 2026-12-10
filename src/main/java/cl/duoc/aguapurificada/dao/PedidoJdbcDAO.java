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