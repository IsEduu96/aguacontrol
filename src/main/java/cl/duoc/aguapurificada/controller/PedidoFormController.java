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
        cmbEstado.setDisable(true);

        cmbLitros.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbMaterial.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbTamano.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbFuncion.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        txtCantidad.textProperty().addListener((obs, antes, ahora) -> actualizarTotal());
        cmbCliente.valueProperty().addListener((obs, antes, ahora) -> actualizarTotal());

        cargarClientes();
        cambiarTipo();
    }

    public void setPedido(Pedido pedido) {
        pedidoEditando = pedido;
        if (pedido == null) {
            lblTitulo.setText("Nuevo pedido");
            return;
        }
        lblTitulo.setText("Editar pedido " + pedido.getCodigo());
        cmbTipo.setValue(pedido.getTipo());
        cmbTipo.setDisable(true);          // el tipo no se cambia al editar
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setEditable(false);      // RF4: el código no es editable
        txtCodigo.setDisable(true);
        seleccionarCliente(pedido.getCliente().getId());
        txtCantidad.setText(String.valueOf(pedido.getCantidad()));
        cmbEstado.setValue(pedido.getEstado());
        cmbEstado.setDisable(false);

        if (pedido instanceof PedidoBidon bidon) {
            cmbLitros.setValue(bidon.getLitros());
            cmbMaterial.setValue(bidon.getMaterial());
        } else if (pedido instanceof PedidoDispensador dispensador) {
            cmbTamano.setValue(dispensador.getTamano());
            cmbFuncion.setValue(dispensador.getFuncion());
        }
        actualizarTotal();
    }

    @FXML
    private void cambiarTipo() {
        boolean esBidon = PedidoBidon.TIPO.equals(cmbTipo.getValue());
        boolean esDispensador = PedidoDispensador.TIPO.equals(cmbTipo.getValue());
        cmbLitros.setDisable(!esBidon);
        cmbMaterial.setDisable(!esBidon);
        cmbTamano.setDisable(!esDispensador);
        cmbFuncion.setDisable(!esDispensador);

        if (pedidoEditando == null && (esBidon || esDispensador)) {
            try {
                txtCodigo.setText(pedidoRepositorio.sugerirCodigo(esBidon ? "BD" : "DP"));
            } catch (PersistenciaException e) {
                txtCodigo.clear();
            }
        }
        actualizarTotal();
    }

    @FXML
    private void nuevoCliente() {
        try {
            FXMLLoader loader = Navegacion.cargar("cliente-form.fxml");
            ClienteFormController controlador = loader.getController();
            controlador.setCliente(null);
            Navegacion.crearVentana(loader, "Clientes | AquaControl", btnGuardar.getScene().getWindow())
                    .showAndWait();
            if (controlador.isGuardado()) {
                cargarClientes();
                cmbCliente.getSelectionModel().selectLast();
            }
        } catch (IOException e) {
            mensaje("No se pudo abrir el formulario de clientes.");
        }
    }

    @FXML
    private void guardar() {
        try {
            Pedido pedido = crearDesdeFormulario();
            if (pedidoEditando != null) {
                pedido.setId(pedidoEditando.getId());
            }
            pedidoRepositorio.guardar(pedido);
            cerrar();
        } catch (IllegalArgumentException e) {
            mensaje(e.getMessage());
        } catch (PersistenciaException e) {
            String detalle = e.getCause() == null ? "" : "\nDetalle MySQL: " + e.getCause().getMessage();
            mensaje(e.getMessage() + detalle);
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }

    // --------------------------------------- apoyo

    private Pedido crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: selecciona el tipo de pedido.");
        }
        int cantidad = leerEntero(txtCantidad.getText(), "Cantidad: debe ser un número entero.");
        Cliente cliente = cmbCliente.getValue();
        EstadoPedido estado = cmbEstado.getValue();
        int id = (pedidoEditando == null) ? 0 : pedidoEditando.getId();

        if (PedidoBidon.TIPO.equals(tipo)) {
            if (cmbLitros.getValue() == null) {
                throw new IllegalArgumentException("Litros: elige 10 o 20.");
            }
            return new PedidoBidon(id, txtCodigo.getText(), cliente, cantidad, estado,
                    cmbLitros.getValue(), cmbMaterial.getValue());
        }
        return new PedidoDispensador(id, txtCodigo.getText(), cliente, cantidad, estado,
                cmbTamano.getValue(), cmbFuncion.getValue());
    }

    private void actualizarTotal() {
        try {
            Pedido borrador = crearDesdeFormulario();
            lblTotal.setText("Total: " + formatoPesos(borrador.calcularTotal()));
        } catch (IllegalArgumentException e) {
            lblTotal.setText("Total: —");
        }
    }

    private void cargarClientes() {
        try {
            cmbCliente.getItems().setAll(clienteRepositorio.listar());
        } catch (PersistenciaException e) {
            mensaje("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void seleccionarCliente(int idCliente) {
        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getId() == idCliente) {
                cmbCliente.setValue(cliente);
                return;
            }
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String formatoPesos(long valor) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor);
    }

    private void mensaje(String texto) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, texto, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}