# AquaControl – Pedidos, clientes y stock de agua purificada

Aplicación de escritorio en Java 21 + JavaFX 21 (Scene Builder) + MySQL (XAMPP) con JDBC.
Integrantes: Ismael Guardia e Ignacio Caceres-Vargas.

## Cómo ejecutarlo
1. Abre XAMPP y enciende MySQL.
2. En phpMyAdmin → pestaña SQL, ejecuta todo `scripts/agua_purificada_mysql.sql` (crea la BD desde cero con datos de prueba ficticios).
3. Revisa usuario, clave y puerto en `conexion/ConexionBD.java` (por defecto root, sin clave, 3306).
4. En IntelliJ recarga Maven y ejecuta `Launcher.java`.

## Arquitectura (MVC + DAO/Repository)
```
Vista (FXML)  →  Controller  →  Repository  →  DAO (interfaz)  →  JdbcDAO  →  MySQL
```
- `model/`: `Pedido` (abstracta), `PedidoBidon`, `PedidoDispensador`, interfaz `Retornable`, enum `EstadoPedido`, `Cliente`, `ProductoStock`.
- `dao/`: interfaces `PedidoDAO`, `ClienteDAO`, `StockDAO` y sus implementaciones JDBC con `PreparedStatement`.
- `repository/`: `PedidoRepository`, `ClienteRepository`, `StockRepository`. Los controllers solo usan estas clases.
- `controller/`: un controller por vista y `Navegacion` para abrir las vistas secundarias.
- `resources/.../view/`: `main-view.fxml`, `pedido-form.fxml`, `cliente-form.fxml`, `stock-form.fxml`, `estilos.css`.

## Reglas del negocio
- Código: `BD-0000` (bidones) o `DP-0000` (dispensadores). Único y no editable.
- Estado: Recibido → En preparación → En ruta → Entregado.
- Bidón: 10 L $2.500 / 20 L $4.000; PET +$1.000 por envase (Policarbonato es retornable).
- Dispensador: pequeño $7.000 / grande $10.000; Frío/Calor $70.000.
- Total del pedido = precio unitario × cantidad (1 a 20).
