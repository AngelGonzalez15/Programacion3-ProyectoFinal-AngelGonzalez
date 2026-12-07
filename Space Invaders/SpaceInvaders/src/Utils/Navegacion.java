package Utils;

import Main.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Cambia la pantalla que se ve en la ventana principal y devuelve su controlador.
public class Navegacion {

    public static <T> T cambiarEscena(String rutaFXML, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegacion.class.getResource(rutaFXML));
            Scene scene = new Scene(loader.load());

            Stage stage = App.stagePrincipal;
            stage.setTitle(titulo);
            stage.setScene(scene);
            stage.show();

            return loader.getController();
        } catch (Exception e) {
            throw new RuntimeException("Error al abrir la pantalla: " + rutaFXML, e);
        }
    }
}
