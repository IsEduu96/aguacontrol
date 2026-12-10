package cl.duoc.aguapurificada.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Configuración típica de MySQL en XAMPP local.
    private static final String URL = "jdbc:mysql://localhost:3306/agua_purificada";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
