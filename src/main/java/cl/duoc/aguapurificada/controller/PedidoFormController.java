package cl.duoc.aguapurificada.controller;

import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.Cliente;
import cl.duoc.aguapurificada.model.EstadoPedido;
import cl.duoc.aguapurificada.model.Pedido;
import cl.duoc.aguapurificada.model.PedidoBidon;
import cl.duoc.aguapurificada.model.PedidoDispensador;
import cl.duoc.aguapurificada.repository.ClienteRepository;
import cl.duoc.aguapurificada.repository.PedidoRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formulario (vista secundaria) para registrar o editar un pedido.
 */
public class PedidoFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<EstadoPedido> cmbEstado;
    @FXML private ComboBox<Integer> cmbLitros;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbFuncion;
    @FXML private Label lblTotal;
    @FXML private Button btnGuardar;

    private final PedidoRepository pedidoRepositorio = new PedidoRepository();
    private final ClienteRepository clienteRepositorio = new ClienteRepository();
    private Pedido pedidoEditando;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(PedidoBidon.TIPO, PedidoDispensador.TIPO);
        cmbLitros.getItems().addAll(10, 20);
        cmbMaterial.getItems().addAll(PedidoBidon.PET, PedidoBidon.POLICARBONATO);
        cmbTamano.getItems().addAll(PedidoDispensador.PEQUENO, PedidoDispensador.GRANDE);
        cmbFuncion.getItems().addAll(PedidoDispensador.NATURAL, PedidoDispensador.FRIO_CALOR);
        cmbEstado.getItems().addAll(EstadoPedido.values());
        cmbEstado.setValue(EstadoPedido.RECIBIDO);
        cmbEstado.setDisable(true); // un pedido nuevo siempre parte en Recibido

        // Cada vez que cambia un dato, se recalcula el total que se ve abajo.
        cmbLitros.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbMaterial.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbTamano.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbFuncion.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        txtCantidad.textProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbCliente.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());

        cargarClientes();
        cambiarTipo();
    }