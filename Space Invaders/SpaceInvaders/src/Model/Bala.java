package Model;


/*
 * Una sola clase para las balas del jugador y de los invasores:
 * lo unico que cambia es la direccion (velocidad negativa sube, positiva baja).
 */
public class Bala extends Entidad {

    private static final long serialVersionUID = 1L;

    public static final double ANCHO = 4;
    public static final double ALTO = 12;

    private final double velocidad; // pixeles por segundo
    private final boolean delJugador;

    public Bala(double x, double y, double velocidad, boolean delJugador) {
        super(x, y, ANCHO, ALTO);
        this.velocidad = velocidad;
        this.delJugador = delJugador;
    }

    @Override
    public void actualizar(double dt) {
        y += velocidad * dt;
    }

    public boolean esDelJugador() {
        return delJugador;
    }
}