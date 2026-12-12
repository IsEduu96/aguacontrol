package cl.duoc.aguapurificada.controller;

import cl.duoc.aguapurificada.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

/**
 * Ayuda a abrir las vistas secundarias (formularios) como ventanas modales.
 * Así no repetimos el mismo código en cada controller.
 */
public final class Navegacion {

    private Navegacion() {
    }

    /** Carga un FXML de la carpeta view. Después de esto, loader.getController() ya existe. */
    public static FXMLLoader cargar(String archivoFxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + archivoFxml));
        loader.load();
        return loader;
    }

    /** Crea una ventana modal (bloquea la ventana de atrás) con la hoja de estilos de la app. */
    public static Stage crearVentana(FXMLLoader loader, String titulo, Window duena) {
        Parent vista = loader.getRoot();
        Scene escena = new Scene(vista);
        escena.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

        Stage ventana = new Stage();
        ventana.initOwner(duena);
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setScene(escena);
        ventana.setTitle(titulo);
        ventana.setResizable(false);
        return ventana;
    }
}