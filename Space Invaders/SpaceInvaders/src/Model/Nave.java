package Model;
/*
 * La nave del jugador. Solo se mueve en horizontal y no puede salirse de la pantalla.
 * Despues de recibir un impacto queda invulnerable un momento (parpadea en pantalla).
 */
public class Nave extends Entidad {

    private static final long serialVersionUID = 1L;

    public static final double ANCHO = 44;
    public static final double ALTO = 48;
    private static final double VELOCIDAD = 300;          // pixeles por segundo
    private static final double TIEMPO_INVULNERABLE = 1.5; // segundos

    private final double limiteDerecho;
    private int vidas;
    private int direccion;            // -1 izquierda, 0 quieta, 1 derecha
    private double tiempoInvulnerable;

    public Nave(double x, double y, double anchoPantalla) {
        super(x, y, ANCHO, ALTO);
        this.limiteDerecho = anchoPantalla;
        this.vidas = 3;
        this.direccion = 0;
        this.tiempoInvulnerable = 0;
    }

    @Override
    public void actualizar(double dt) {
        x += direccion * VELOCIDAD * dt;
        if (x < 0) {
            x = 0;
        }
        if (x > limiteDerecho - getAncho()) { // se resta el ancho porque x es la esquina izquierda
            x = limiteDerecho - getAncho();
        }
        if (tiempoInvulnerable > 0) {
            tiempoInvulnerable -= dt;
        }
    }

    public void setDireccion(int direccion) {
        this.direccion = direccion;
    }

    // devuelve true si de verdad perdio una vida (no estaba invulnerable)
    public boolean recibirImpacto() {
        if (esInvulnerable()) {
            return false;
        }
        vidas--;
        tiempoInvulnerable = TIEMPO_INVULNERABLE;
        return true;
    }

    public boolean esInvulnerable() {
        return tiempoInvulnerable > 0;
    }

    public boolean estaViva() {
        return vidas > 0;
    }

    public int getVidas() {
        return vidas;
    }
}
