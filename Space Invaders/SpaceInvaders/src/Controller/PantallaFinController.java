package Controller;

import Engine.Juego;
import Utils.ArchivoJuegoException;
import Utils.ArchivoPuntajes;
import Utils.Navegacion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class PantallaFinController {

    @FXML
    private Label lblPuntos;

    @FXML
    private Label lblOleada;

    @FXML
    private HBox cajaNombre;

    @FXML
    private TextField txtNombre;

    @FXML
    private Button btnGuardar;

    @FXML
    private Label lblTop;

    @FXML
    private Label lblMensaje;

    private int puntos;

    public void setResultado(int puntos, int oleada) {
        this.puntos = puntos;
        lblPuntos.setText(String.valueOf(puntos));
        lblOleada.setText(String.valueOf(oleada));

        boolean entra = puntos > 0 && ArchivoPuntajes.entraAlTop(puntos);
        cajaNombre.setVisible(entra);
        cajaNombre.setManaged(entra);
        if (entra) {
            lblMensaje.setText("Nuevo puntaje en el top 5! Escribe tu nombre.");
            Platform.runLater(() -> txtNombre.requestFocus());
        }
        mostrarTop();
    }

    private void mostrarTop() {
        try {
            lblTop.setText(PantallaPrincipalController.textoTop(ArchivoPuntajes.cargarTop()));
        } catch (ArchivoJuegoException e) {
            lblTop.setText("(sin puntajes)");
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void guardarPuntaje() {
        try {
            lblTop.setText(PantallaPrincipalController.textoTop(ArchivoPuntajes.guardar(txtNombre.getText(), puntos)));
            lblMensaje.setText("Puntaje guardado");
            btnGuardar.setDisable(true);
            txtNombre.setDisable(true);
        } catch (ArchivoJuegoException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void reiniciar() {
        PantallaJuegoController controller = Navegacion.cambiarEscena("/View/PantallaJuego.fxml", "Space Invaders");
        controller.iniciar(new Juego());
    }

    @FXML
    private void volverAlMenu() {
        Navegacion.cambiarEscena("/View/PantallaPrincipal.fxml", "Space Invaders");
    }
}