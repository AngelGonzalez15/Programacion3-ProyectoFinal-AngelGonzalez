package Controller;



import java.util.List;

import Engine.Juego;
import Model.EstadoPartida;
import Model.Puntaje;
import Utils.ArchivoJuegoException;
import Utils.ArchivoPartida;
import Utils.ArchivoPuntajes;
import Utils.Navegacion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class PantallaPrincipalController {

    @FXML
    private Button btnContinuar;

    @FXML
    private Label lblTop;

    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        btnContinuar.setDisable(!ArchivoPartida.existe()); // solo si hay partida guardada
        mostrarTop();
    }

    private void mostrarTop() {
        try {
            lblTop.setText(textoTop(ArchivoPuntajes.cargarTop()));
        } catch (ArchivoJuegoException e) {
            lblTop.setText("(sin puntajes)");
            lblMensaje.setText(e.getMessage());
        }
    }

    // arma el texto del top 5, un puntaje por linea
    public static String textoTop(List<Puntaje> top) {
        if (top.isEmpty()) {
            return "Todavia no hay puntajes";
        }
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < top.size(); i++) {
            Puntaje p = top.get(i);
            texto.append(String.format("%d. %-12s %6d%n", i + 1, p.getNombre(), p.getPuntos()));
        }
        return texto.toString();
    }

    @FXML
    private void jugar() {
        PantallaJuegoController controller = Navegacion.cambiarEscena("/View/PantallaJuego.fxml", "Space Invaders");
        controller.iniciar(new Juego());
    }

    @FXML
    private void continuar() {
        try {
            EstadoPartida estado = ArchivoPartida.cargar();
            PantallaJuegoController controller = Navegacion.cambiarEscena("/View/PantallaJuego.fxml", "Space Invaders");
            controller.iniciar(new Juego(estado));
        } catch (ArchivoJuegoException e) {
            lblMensaje.setText(e.getMessage()); // el programa sigue en el menu
            btnContinuar.setDisable(true);
        }
    }

    @FXML
    private void salir() {
        Platform.exit();
    }
}
