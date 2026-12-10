package cl.duoc.aguapurificada.controller;

import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.Cliente;
import cl.duoc.aguapurificada.model.Pedido;
import cl.duoc.aguapurificada.model.PedidoBidon;
import cl.duoc.aguapurificada.model.PedidoDispensador;
import cl.duoc.aguapurificada.model.ProductoStock;
import cl.duoc.aguapurificada.repository.ClienteRepository;
import cl.duoc.aguapurificada.repository.PedidoRepository;
import cl.duoc.aguapurificada.repository.StockRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final String VISTA_PEDIDOS = "Pedidos";
    private static final String VISTA_CLIENTES = "Clientes";
    private static final String VISTA_STOCK = "Stock";
    private static final String TODOS = "Todos";

    @FXML private ComboBox<String> cmbVista;
    @FXML private Button btnNuevoPedido;

    // Búsqueda e indicadores (solo para pedidos)
    @FXML private HBox barraBusqueda;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblCantidadPedidos;
    @FXML private Label lblTotalPedidos;

    // Tabla de pedidos
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colDetalle;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, Integer> colCantidadPedido;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colTotal;

    // Tabla de clientes
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colClienteId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;

    // Tabla de stock
    @FXML private TableView<ProductoStock> tablaStock;
    @FXML private TableColumn<ProductoStock, Integer> colStockId;
    @FXML private TableColumn<ProductoStock, String> colProducto;
    @FXML private TableColumn<ProductoStock, Integer> colCantidad;
    @FXML private TableColumn<ProductoStock, String> colPrecioUnitario;
    @FXML private TableColumn<ProductoStock, String> colValorTotal;

    @FXML private Label lblEstado;

    private final PedidoRepository pedidoRepositorio = new PedidoRepository();
    private final ClienteRepository clienteRepositorio = new ClienteRepository();
    private final StockRepository stockRepositorio = new StockRepository();

    @FXML
    private void initialize() {
        // Pedidos: getTipo(), getDetalle() y calcularTotal() son polimórficos.
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTipo()));
        colDetalle.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDetalle()));
        colCliente.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCliente().getNombre()));
        colCantidadPedido.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colEstado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEstado().getEtiqueta()));
        colTotal.setCellValueFactory(d -> new ReadOnlyStringWrapper(formatoPesos(d.getValue().calcularTotal())));

        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        colStockId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnitario.setCellValueFactory(d -> new ReadOnlyStringWrapper(formatoPesos(d.getValue().getPrecioUnitario())));
        colValorTotal.setCellValueFactory(d -> new ReadOnlyStringWrapper(formatoPesos(d.getValue().getValorTotal())));

        // búsqueda en tiempo real. Cada letra que se escribe vuelve a filtrar.
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> aplicarFiltro());
        cmbFiltroTipo.getItems().addAll(TODOS, PedidoBidon.TIPO, PedidoDispensador.TIPO);
        cmbFiltroTipo.setValue(TODOS);
        cmbFiltroTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltro());

        cmbVista.getItems().addAll(VISTA_PEDIDOS, VISTA_CLIENTES, VISTA_STOCK);
        cmbVista.setValue(VISTA_PEDIDOS);
        cambiarVista();
        recargar();
    }
}