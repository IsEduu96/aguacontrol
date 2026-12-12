package cl.duoc.aguapurificada.controller;

import cl.duoc.aguapurificada.dao.PersistenciaException;
import cl.duoc.aguapurificada.model.ProductoStock;
import cl.duoc.aguapurificada.repository.StockRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.text.NumberFormat;
import java.util.Locale;

public class StockFormController {

    @FXML private Label lblTitulo;
    @FXML private Label lblCantidad;
    @FXML private Label lblMovimiento;
    @FXML private Label lblPrecio;
    @FXML private ComboBox<String> cmbProducto;
    @FXML private ComboBox<String> cmbMovimiento;
    @FXML private TextField txtCantidad;
    @FXML private Button btnGuardar;

    private final StockRepository repositorio = new StockRepository();
    private ProductoStock productoEditando;

    @FXML
    private void initialize() {
        cmbProducto.getItems().addAll(
                "Dispensador pequeño",
                "Dispensador grande",
                "Máquina frío/calor",
                "Bidón de 20 litros",
                "Bidón de 10 litros"
        );
        cmbMovimiento.getItems().addAll("Agregar (+)", "Retirar (-)");
        cmbMovimiento.getSelectionModel().select("Agregar (+)");
        actualizarPrecio();
    }

    // Con null registramos movimiento; con un objeto editamos el total.
    public void setProducto(ProductoStock producto) {
        productoEditando = producto;
        if (producto == null) {
            lblTitulo.setText("Registrar movimiento de stock");
            lblCantidad.setText("Unidades:");
        } else {
            lblTitulo.setText("Editar cantidad total");
            lblCantidad.setText("Nueva cantidad total:");
            cmbProducto.setValue(producto.getProducto());
            cmbProducto.setDisable(true);
            actualizarPrecio();
            txtCantidad.setText(String.valueOf(producto.getCantidad()));
            lblMovimiento.setVisible(false);
            lblMovimiento.setManaged(false);
            cmbMovimiento.setVisible(false);
            cmbMovimiento.setManaged(false);
        }
    }

    @FXML
    private void actualizarPrecio() {
        String nombre = cmbProducto.getValue();
        if (nombre == null) {
            lblPrecio.setText("Selecciona un producto");
        } else {
            int precio = ProductoStock.precioSegunProducto(nombre);
            lblPrecio.setText("$" + NumberFormat.getIntegerInstance(
                    Locale.forLanguageTag("es-CL")).format(precio) + " CLP");
        }
    }

    @FXML
    private void guardar() {
        String nombre = cmbProducto.getValue();
        if (nombre == null) {
            mensaje("Selecciona un producto.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            mensaje("La cantidad debe ser un número entero.");
            return;
        }

        if (cantidad < 0 || (productoEditando == null && cantidad == 0)) {
            mensaje("Para agregar o retirar ingresa un número mayor que cero.");
            return;
        }

        try {
            if (productoEditando != null) {
                // Editar: cambia la cantidad total del producto.
                repositorio.actualizarCantidad(productoEditando, cantidad);
            } else {
                boolean agregar = "Agregar (+)".equals(cmbMovimiento.getValue());
                repositorio.registrarMovimiento(nombre, cantidad, agregar); // SUMA o RESTA
            }
            cerrar();
        } catch (PersistenciaException e) {
            String detalle = e.getCause() == null ? "" : "\nDetalle MySQL: " + e.getCause().getMessage();
            mensaje(e.getMessage() + detalle);
        } catch (IllegalArgumentException e) {
            mensaje(e.getMessage());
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