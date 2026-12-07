package View;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Engine.Juego;
import Model.Bala;
import Model.Entidad;
import Model.Invasor;
import Model.Nave;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/*
 * Dibuja el juego en el Canvas. Lee los datos del Juego pero nunca los cambia.
 * Si falta alguna imagen en Resources/img, dibuja una figura de color en su lugar,
 * asi el juego funciona aunque todavia no esten los sprites.
 */
public class Renderizador {

    private static final double VELOCIDAD_FONDO = 30; // pixeles por segundo

    private final Image fondo;
    private final Image nave;
    private final Image[] invasores; // indice = tipo de invasor (1, 2, 3)
    private final List<double[]> estrellas;
    private double desplazamientoFondo;

    public Renderizador() {
        fondo = cargarImagen("fondo");
        nave = cargarImagen("nave");
        invasores = new Image[] { null, cargarImagen("invasor1"), cargarImagen("invasor2"), cargarImagen("invasor3") };

        // estrellas para el fondo cuando no hay imagen de fondo
        estrellas = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < 90; i++) {
            estrellas.add(new double[] { random.nextDouble() * Juego.ANCHO, random.nextDouble() * Juego.ALTO,
                    1 + random.nextDouble() * 2 });
        }
    }

    // busca nombre.png y luego nombre.gif; si no existe devuelve null
    private Image cargarImagen(String nombre) {
        for (String extension : new String[] { ".png", ".gif", ".jpg" }) {
            InputStream entrada = getClass().getResourceAsStream("/Resources/img/" + nombre + extension);
            if (entrada != null) {
                return new Image(entrada);
            }
        }
        return null;
    }

    public void dibujar(GraphicsContext gc, Juego juego, double dt, boolean pausado) {
        gc.setImageSmoothing(false); // sin suavizado: el pixel art se ve nitido al agrandarlo
        dibujarFondo(gc, dt);
        dibujarInvasores(gc, juego.getInvasores());
        dibujarNave(gc, juego.getNave());
        dibujarBalas(gc, juego.getBalas());

        String mensaje = juego.getMensaje();
        if (pausado) {
            dibujarTextoCentral(gc, "PAUSA", "P: continuar   G: guardar partida   ESC: menu");
        } else if (mensaje != null) {
            dibujarTextoCentral(gc, mensaje, null);
        }
    }

    // dos copias del fondo una arriba de la otra que bajan juntas
    private void dibujarFondo(GraphicsContext gc, double dt) {
        desplazamientoFondo += VELOCIDAD_FONDO * dt;
        if (desplazamientoFondo >= Juego.ALTO) {
            desplazamientoFondo = 0;
        }

        if (fondo != null) {
            gc.drawImage(fondo, 0, desplazamientoFondo - Juego.ALTO, Juego.ANCHO, Juego.ALTO);
            gc.drawImage(fondo, 0, desplazamientoFondo, Juego.ANCHO, Juego.ALTO);
            return;
        }

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Juego.ANCHO, Juego.ALTO);
        gc.setFill(Color.WHITE);
        for (double[] e : estrellas) {
            double y = (e[1] + desplazamientoFondo * e[2] / 2) % Juego.ALTO; // las grandes bajan mas rapido
            gc.fillRect(e[0], y, e[2], e[2]);
        }
    }

    private void dibujarNave(GraphicsContext gc, Nave n) {
        // parpadea mientras es invulnerable
        if (n.esInvulnerable() && (System.currentTimeMillis() / 100) % 2 == 0) {
            return;
        }
        if (nave != null) {
            dibujarAjustada(gc, nave, n);
        } else {
            gc.setFill(Color.LIMEGREEN);
            gc.fillRect(n.getX(), n.getY() + n.getAlto() / 2, n.getAncho(), n.getAlto() / 2);
            gc.fillRect(n.getCentroX() - 4, n.getY(), 8, n.getAlto() / 2);
        }
    }

    private void dibujarInvasores(GraphicsContext gc, List<Invasor> lista) {
        for (Invasor inv : lista) {
            if (!inv.estaActivo()) {
                continue;
            }
            Image imagen = invasores[inv.getTipo()];
            if (imagen != null) {
                dibujarAjustada(gc, imagen, inv);
            } else {
                gc.setFill(colorDeTipo(inv.getTipo()));
                gc.fillRoundRect(inv.getX(), inv.getY(), inv.getAncho(), inv.getAlto(), 10, 10);
            }
        }
    }

    // dibuja la imagen dentro del espacio de la entidad sin deformarla (conserva su forma y la centra)
    private void dibujarAjustada(GraphicsContext gc, Image imagen, Entidad e) {
        double escala = Math.min(e.getAncho() / imagen.getWidth(), e.getAlto() / imagen.getHeight());
        double ancho = imagen.getWidth() * escala;
        double alto = imagen.getHeight() * escala;
        double x = e.getX() + (e.getAncho() - ancho) / 2;
        double y = e.getY() + (e.getAlto() - alto) / 2;
        gc.drawImage(imagen, x, y, ancho, alto);
    }

    private Color colorDeTipo(int tipo) {
        switch (tipo) {
            case 3:
                return Color.MAGENTA;
            case 2:
                return Color.DEEPSKYBLUE;
            default:
                return Color.ORANGE;
        }
    }

    private void dibujarBalas(GraphicsContext gc, List<Bala> balas) {
        for (Bala b : balas) {
            gc.setFill(b.esDelJugador() ? Color.YELLOW : Color.RED);
            gc.fillRect(b.getX(), b.getY(), b.getAncho(), b.getAlto());
        }
    }

    private void dibujarTextoCentral(GraphicsContext gc, String titulo, String subtitulo) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 40));
        gc.fillText(titulo, Juego.ANCHO / 2, Juego.ALTO / 2);
        if (subtitulo != null) {
            gc.setFont(Font.font("Consolas", 16));
            gc.fillText(subtitulo, Juego.ANCHO / 2, Juego.ALTO / 2 + 35);
        }
    }
}
