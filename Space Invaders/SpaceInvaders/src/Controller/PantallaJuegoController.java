package Controller;

import Engine.Juego;
import Utils.ArchivoJuegoException;
import Utils.ArchivoPartida;
import Utils.Navegacion;
import View.Renderizador;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;

/*
 * Pantalla de juego: lee el teclado, en cada cuadro le pide al Juego que se
 * actualice y al Renderizador que lo dibuje, y refresca puntaje, vidas y oleada.
 */
public class PantallaJuegoController {

    @FXML
    private BorderPane rootPane;

    @FXML
    private Canvas canvasJuego;

    @FXML
    private Label lblPuntaje;

    @FXML
    private Label lblVidas;

    @FXML
    private Label lblOleada;

    @FXML
    private Label lblEstado;

    private Juego juego;
    private Renderizador renderizador;
    private AnimationTimer bucle;
    private boolean teclaIzq;
    private boolean teclaDer;
    private boolean pausado;

    public void iniciar(Juego juego) {
        this.juego = juego;
        this.renderizador = new Renderizador();

        rootPane.setOnKeyPressed(this::teclaPresionada);
        rootPane.setOnKeyReleased(this::teclaSoltada);
        rootPane.setFocusTraversable(true);
        Platform.runLater(() -> rootPane.requestFocus());

        bucle = new AnimationTimer() {
            private long anterior = 0;

            @Override
            public void handle(long ahora) { // se llama unas 60 veces por segundo
                double dt = (anterior == 0) ? 0 : (ahora - anterior) / 1_000_000_000.0;
                anterior = ahora;
                cuadro(dt);
            }
        };
        bucle.start();
    }

    private void cuadro(double dt) {
        if (!pausado) {
            juego.setMovimiento(teclaIzq, teclaDer);
            juego.actualizar(dt);
        }
        renderizador.dibujar(canvasJuego.getGraphicsContext2D(), juego, pausado ? 0 : dt, pausado);
        lblPuntaje.setText(String.valueOf(juego.getPuntos()));
        lblVidas.setText(String.valueOf(juego.getVidas()));
        lblOleada.setText(String.valueOf(juego.getOleada()));

        if (juego.estaTerminado()) {
            bucle.stop();
            ArchivoPartida.borrar(); // una partida perdida no se puede continuar
            Platform.runLater(this::irAFinDePartida);
        }
    }

    private void irAFinDePartida() {
        PantallaFinController controller = Navegacion.cambiarEscena("/View/PantallaFin.fxml", "Fin de la partida");
        controller.setResultado(juego.getPuntos(), juego.getOleada());
    }

    private void teclaPresionada(KeyEvent evento) {
        KeyCode tecla = evento.getCode();
        if (tecla == KeyCode.LEFT || tecla == KeyCode.A) {
            teclaIzq = true;
        } else if (tecla == KeyCode.RIGHT || tecla == KeyCode.D) {
            teclaDer = true;
        } else if (tecla == KeyCode.SPACE && !pausado) {
            juego.dispararJugador();
        } else if (tecla == KeyCode.P) {
            pausado = !pausado;
            lblEstado.setText("");
        } else if (tecla == KeyCode.G && pausado) {
            guardarPartida();
        } else if (tecla == KeyCode.ESCAPE) {
            bucle.stop();
            Navegacion.cambiarEscena("/View/PantallaPrincipal.fxml", "Space Invaders");
        }
    }

    private void teclaSoltada(KeyEvent evento) {
        KeyCode tecla = evento.getCode();
        if (tecla == KeyCode.LEFT || tecla == KeyCode.A) {
            teclaIzq = false;
        } else if (tecla == KeyCode.RIGHT || tecla == KeyCode.D) {
            teclaDer = false;
        }
    }

    private void guardarPartida() {
        try {
            ArchivoPartida.guardar(juego.crearEstado());
            lblEstado.setText("Partida guardada");
        } catch (ArchivoJuegoException e) {
            lblEstado.setText(e.getMessage());
        }
    }
}
