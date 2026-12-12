package cl.duoc.aguapurificada.controller;

import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.Cliente;
import cl.duoc.aguapurificada.repository.ClienteRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private Button btnGuardar;

    private final ClienteRepository repositorio = new ClienteRepository();
    private Cliente clienteEditando;
    private boolean guardado = false;

    // Si recibe null, agrega un cliente; si recibe un cliente, lo edita.
    public void setCliente(Cliente cliente) {
        clienteEditando = cliente;
        if (cliente == null) {
            lblTitulo.setText("Agregar cliente");
        } else {
            lblTitulo.setText("Editar cliente");
            txtNombre.setText(cliente.getNombre());
            txtRut.setText(cliente.getRut());
            txtTelefono.setText(cliente.getTelefono());
            txtDireccion.setText(cliente.getDireccion());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void guardar() {
        try {
            int id = (clienteEditando == null) ? 0 : clienteEditando.getId();
            // El constructor llama a los setters, y los setters validan cada dato.
            Cliente cliente = new Cliente(id, txtNombre.getText(), txtRut.getText(),
                    txtTelefono.getText(), txtDireccion.getText());
            repositorio.guardar(cliente);
            guardado = true;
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

    private void mensaje(String texto) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, texto, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}