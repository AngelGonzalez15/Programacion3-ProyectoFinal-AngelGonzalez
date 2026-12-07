package Model;

import java.io.Serializable;

/*
 * Clase abstracta base de todo lo que aparece en pantalla (nave, invasores y balas).
 * Guarda la posicion, el tamano y si sigue activa. Cada subclase decide como se
 * actualiza en cada cuadro (polimorfismo con actualizar()).
 * Es Serializable para poder guardar la partida.
 */

public abstract class Entidad implements Serializable {

    private static final long serialVersionUID = 1L;

    protected double x;
    protected double y;
    private final double ancho;
    private final double alto;
    private boolean activo;

    public Entidad(double x, double y, double ancho, double alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.activo = true;
    }

    // dt = segundos que pasaron desde el cuadro anterior
    public abstract void actualizar(double dt);

    // colision por rectangulos usando el tamano real de cada entidad
    public boolean colisionaCon(Entidad otra) {
        return activo && otra.activo
                && x < otra.x + otra.ancho
                && x + ancho > otra.x
                && y < otra.y + otra.alto
                && y + alto > otra.y;
    }

    public void desactivar() {
        activo = false;
    }

    public boolean estaActivo() {
        return activo;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getAncho() {
        return ancho;
    }

    public double getAlto() {
        return alto;
    }

    public double getCentroX() {
        return x + ancho / 2;
    }
}
    

