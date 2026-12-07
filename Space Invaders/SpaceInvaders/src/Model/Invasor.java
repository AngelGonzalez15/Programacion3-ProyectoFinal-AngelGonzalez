package Model;

/*
 * Clase abstracta de los invasores. Cada tipo de invasor (subclase) define
 * cuantos puntos da, que tan seguido dispara y que sprite usa.
 * Asi el juego trata a todos como "Invasor" sin preguntar de que tipo es.
 */
public abstract class Invasor extends Entidad {

    private static final long serialVersionUID = 1L;

    public static final double ANCHO = 40;
    public static final double ALTO = 30;

    public Invasor(double x, double y) {
        super(x, y, ANCHO, ALTO);
    }

    // la Formacion es la que mueve a todos juntos, por eso aqui solo se desplaza
    public void mover(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void actualizar(double dt) {
        // los invasores no se mueven solos: los mueve la Formacion como un bloque
    }

    public abstract int getPuntos();

    // probabilidad (0 a 1) de disparar cuando le toca su turno
    public abstract double getProbabilidadDisparo();

    // 1, 2 o 3: lo usa la vista para elegir el sprite
    public abstract int getTipo();
}
