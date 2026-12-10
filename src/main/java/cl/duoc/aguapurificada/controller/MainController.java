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

    // ---------------------------------------- vistas

    @FXML
    private void cambiarVista() {
        String vista = cmbVista.getValue();
        mostrar(tablaPedidos, VISTA_PEDIDOS.equals(vista));
        mostrar(barraBusqueda, VISTA_PEDIDOS.equals(vista));
        mostrar(tablaClientes, VISTA_CLIENTES.equals(vista));
        mostrar(tablaStock, VISTA_STOCK.equals(vista));
    }

    private void mostrar(javafx.scene.Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    @FXML
    private void recargar() {
        try {
            pedidoRepositorio.listar();
            aplicarFiltro();
            tablaClientes.getItems().setAll(clienteRepositorio.listar());
            tablaStock.getItems().setAll(stockRepositorio.listar());
            lblEstado.setText("Datos cargados desde MySQL");
        } catch (PersistenciaException e) {
            String detalle = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
            lblEstado.setText("Error de base de datos: " + detalle);
        }
    }

    private void aplicarFiltro() {
        String tipo = TODOS.equals(cmbFiltroTipo.getValue()) ? null : cmbFiltroTipo.getValue();
        List<Pedido> filtrados = pedidoRepositorio.buscar(txtBuscar.getText(), tipo);
        tablaPedidos.getItems().setAll(filtrados);
        lblCantidadPedidos.setText("Pedidos: " + pedidoRepositorio.contar(filtrados));
        lblTotalPedidos.setText("Total: " + formatoPesos(pedidoRepositorio.sumarTotales(filtrados)));
    }

    // -------------------------------------- botones de arriba

    @FXML
    private void abrirPedido() {
        abrirFormularioPedido(null);
    }

    @FXML
    private void abrirCliente() {
        abrirFormularioCliente(null);
    }

    @FXML
    private void abrirStock() {
        abrirFormularioStock(null);
    }

    // ------------------------------------------------------------ botones de abajo

    @FXML
    private void editarSeleccionado() {
        String vista = cmbVista.getValue();
        if (VISTA_PEDIDOS.equals(vista)) {
            Pedido pedido = tablaPedidos.getSelectionModel().getSelectedItem();
            if (pedido == null) {
                aviso("Selecciona un pedido para editar.");
                return;
            }
            abrirFormularioPedido(pedido);
        } else if (VISTA_CLIENTES.equals(vista)) {
            Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
            if (cliente == null) {
                aviso("Selecciona un cliente para editar.");
                return;
            }
            abrirFormularioCliente(cliente);
        } else {
            ProductoStock producto = tablaStock.getSelectionModel().getSelectedItem();
            if (producto == null) {
                aviso("Selecciona un producto para editar.");
                return;
            }
            abrirFormularioStock(producto);
        }
    }

    @FXML
    private void eliminarSeleccionado() {
        String vista = cmbVista.getValue();
        try {
            if (VISTA_PEDIDOS.equals(vista)) {
                Pedido pedido = tablaPedidos.getSelectionModel().getSelectedItem();
                if (pedido == null) {
                    aviso("Selecciona un pedido para eliminar.");
                    return;
                }
                if (confirmar("¿Eliminar el pedido " + pedido.getCodigo() + "?")) {
                    pedidoRepositorio.eliminar(pedido);
                }
            } else if (VISTA_CLIENTES.equals(vista)) {
                Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
                if (cliente == null) {
                    aviso("Selecciona un cliente para eliminar.");
                    return;
                }
                if (confirmar("¿Eliminar al cliente " + cliente.getNombre() + "?")) {
                    clienteRepositorio.eliminar(cliente);
                }
            } else {
                ProductoStock producto = tablaStock.getSelectionModel().getSelectedItem();
                if (producto == null) {
                    aviso("Selecciona un producto para eliminar.");
                    return;
                }
                if (confirmar("¿Eliminar " + producto.getProducto() + " del inventario?")) {
                    stockRepositorio.eliminar(producto);
                }
            }
            recargar();
        } catch (PersistenciaException e) {
            error(e.getMessage());
        }
    }

    // --------------------------------------------------------------- navegación a vistas secundarias

    private void abrirFormularioPedido(Pedido pedido) {
        try {
            FXMLLoader loader = Navegacion.cargar("pedido-form.fxml");
            PedidoFormController controlador = loader.getController();
            controlador.setPedido(pedido);
            Navegacion.crearVentana(loader, "Pedidos | AquaControl", ventana()).showAndWait();
            recargar();
        } catch (IOException e) {
            error("No se pudo abrir el formulario de pedidos.");
        }
    }

    private void abrirFormularioCliente(Cliente cliente) {
        try {
            FXMLLoader loader = Navegacion.cargar("cliente-form.fxml");
            ClienteFormController controlador = loader.getController();
            controlador.setCliente(cliente);
            Navegacion.crearVentana(loader, "Clientes | AquaControl", ventana()).showAndWait();
            cmbVista.setValue(VISTA_CLIENTES);
            cambiarVista();
            recargar();
        } catch (IOException e) {
            error("No se pudo abrir el formulario de clientes.");
        }
    }

    private void abrirFormularioStock(ProductoStock producto) {
        try {
            FXMLLoader loader = Navegacion.cargar("stock-form.fxml");
            StockFormController controlador = loader.getController();
            controlador.setProducto(producto);
            Navegacion.crearVentana(loader, "Stock | AquaControl", ventana()).showAndWait();
            cmbVista.setValue(VISTA_STOCK);
            cambiarVista();
            recargar();
        } catch (IOException e) {
            error("No se pudo abrir el formulario de stock.");
        }
    }

    private javafx.stage.Window ventana() {
        return btnNuevoPedido.getScene().getWindow();
    }

    // ---------------------------------------------------- mensajes y formato

    private static String formatoPesos(long valor) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor);
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void aviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void error(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setHeaderText("No se pudo completar la operación");
        alerta.showAndWait();
    }

}