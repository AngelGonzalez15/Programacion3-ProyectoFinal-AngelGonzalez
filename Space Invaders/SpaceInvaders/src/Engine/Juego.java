package Engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import Model.Bala;
import Model.EstadoPartida;
import Model.Formacion;
import Model.Invasor;
import Model.Nave;

/*
 * Toda la logica del juego, SIN nada de JavaFX: mover, disparar, colisiones,
 * oleadas, vidas y puntaje. La pantalla solo le dice que teclas estan presionadas,
 * llama a actualizar() en cada cuadro y despues dibuja lo que este Juego le diga.
 */
public class Juego {

    public static final double ANCHO = 800;
    public static final double ALTO = 600;
    private static final double MARGEN = 10;
    private static final int COLUMNAS = 8;

    private Nave nave;
    private Formacion formacion;
    private Bala balaJugador;                 // solo una bala del jugador a la vez
    private final List<Bala> balasInvasores;
    private int puntos;
    private int oleada;
    private boolean terminado;
    private double tiempoDesdeDisparo;
    private double tiempoMensaje;
    private String mensaje;
    private final Random random;

    // partida nueva
    public Juego() {
        this.balasInvasores = new ArrayList<>();
        this.random = new Random();
        this.nave = new Nave(ANCHO / 2 - Nave.ANCHO / 2, ALTO - 60, ANCHO);
        this.puntos = 0;
        this.oleada = 1;
        this.formacion = crearFormacion();
        mostrarMensaje("OLEADA 1");
    }

    // partida cargada desde archivo
    public Juego(EstadoPartida estado) {
        this.balasInvasores = new ArrayList<>();
        this.random = new Random();
        this.nave = estado.getNave();
        this.formacion = estado.getFormacion();
        this.puntos = estado.getPuntos();
        this.oleada = estado.getOleada();
        mostrarMensaje("PARTIDA CARGADA");
    }

    // cada oleada empieza mas abajo, mas rapida y con mas filas (minimo 4 x 8)
    private Formacion crearFormacion() {
        int filas = Math.min(4 + (oleada - 1) / 2, 6);
        double velocidad = 30 + (oleada - 1) * 12;
        double xInicial = (ANCHO - Formacion.anchoTotal(COLUMNAS)) / 2;
        double yInicial = 60 + Math.min(oleada - 1, 5) * 15;
        return new Formacion(filas, COLUMNAS, xInicial, yInicial, velocidad);
    }

    // se llama en cada cuadro; dt = segundos desde el cuadro anterior
    public void actualizar(double dt) {
        if (terminado) {
            return;
        }
        dt = Math.min(dt, 0.05); // evita saltos grandes si la ventana se congela

        nave.actualizar(dt);
        formacion.actualizar(dt, MARGEN, ANCHO - MARGEN);
        moverBalas(dt);
        dispararInvasores(dt);
        detectarColisiones();
        limpiarBalas();
        revisarFinDeOleada();
        revisarFinDePartida();

        if (tiempoMensaje > 0) {
            tiempoMensaje -= dt;
        }
    }

    // la pantalla avisa que flechas estan presionadas
    public void setMovimiento(boolean izquierda, boolean derecha) {
        int direccion = 0;
        if (izquierda) {
            direccion -= 1;
        }
        if (derecha) {
            direccion += 1;
        }
        nave.setDireccion(direccion);
    }

    // solo dispara si no hay otra bala del jugador en pantalla
    public void dispararJugador() {
        if (terminado || balaJugador != null) {
            return;
        }
        balaJugador = new Bala(nave.getCentroX() - Bala.ANCHO / 2, nave.getY() - Bala.ALTO, -480, true);
    }

    private void moverBalas(double dt) {
        if (balaJugador != null) {
            balaJugador.actualizar(dt);
        }
        for (Bala b : balasInvasores) {
            b.actualizar(dt);
        }
    }

    /*
     * Cada cierto tiempo se elige al azar un invasor que pueda disparar.
     * Si dispara o no depende de su tipo (polimorfismo: getProbabilidadDisparo()).
     * En cada oleada el intervalo es mas corto y caben mas balas en pantalla.
     */
    private void dispararInvasores(double dt) {
        tiempoDesdeDisparo += dt;
        double intervalo = Math.max(0.3, 1.0 - (oleada - 1) * 0.12);
        int maximoBalas = 2 + oleada;
        if (tiempoDesdeDisparo < intervalo || balasInvasores.size() >= maximoBalas) {
            return;
        }
        tiempoDesdeDisparo = 0;

        List<Invasor> tiradores = formacion.getTiradores();
        if (tiradores.isEmpty()) {
            return;
        }
        Invasor tirador = tiradores.get(random.nextInt(tiradores.size()));
        if (random.nextDouble() < tirador.getProbabilidadDisparo()) {
            double velocidad = 200 + oleada * 20;
            balasInvasores.add(new Bala(tirador.getCentroX() - Bala.ANCHO / 2,
                    tirador.getY() + tirador.getAlto(), velocidad, false));
        }
    }

    private void detectarColisiones() {
        // bala del jugador contra invasores
        if (balaJugador != null) {
            for (Invasor inv : formacion.getInvasores()) {
                if (balaJugador.colisionaCon(inv)) {
                    inv.desactivar();
                    puntos += inv.getPuntos(); // cada tipo da puntos distintos
                    balaJugador.desactivar();
                    break;
                }
            }
        }

        // balas de los invasores contra la nave
        for (Bala b : balasInvasores) {
            if (b.colisionaCon(nave)) {
                b.desactivar();
                nave.recibirImpacto();
            }
        }
    }

    // quita las balas que chocaron o salieron de la pantalla
    private void limpiarBalas() {
        if (balaJugador != null && (!balaJugador.estaActivo() || balaJugador.getY() + Bala.ALTO < 0)) {
            balaJugador = null;
        }
        balasInvasores.removeIf(b -> !b.estaActivo() || b.getY() > ALTO);
    }

    private void revisarFinDeOleada() {
        if (formacion.quedanVivos()) {
            return;
        }
        oleada++;
        formacion = crearFormacion();
        balasInvasores.clear();
        balaJugador = null;
        mostrarMensaje("OLEADA " + oleada);
    }

    // se acaba si no quedan vidas o si los invasores llegan a la altura de la nave
    private void revisarFinDePartida() {
        if (!nave.estaViva() || formacion.getLimiteInferior() >= nave.getY()) {
            terminado = true;
        }
    }

    private void mostrarMensaje(String texto) {
        mensaje = texto;
        tiempoMensaje = 2;
    }

    public EstadoPartida crearEstado() {
        return new EstadoPartida(nave, formacion, puntos, oleada);
    }

    // ---- getters que usa la pantalla para dibujar ----

    public Nave getNave() {
        return nave;
    }

    public List<Invasor> getInvasores() {
        return formacion.getInvasores();
    }

    public List<Bala> getBalas() {
        List<Bala> todas = new ArrayList<>(balasInvasores);
        if (balaJugador != null) {
            todas.add(balaJugador);
        }
        return Collections.unmodifiableList(todas);
    }

    public int getPuntos() {
        return puntos;
    }

    public int getOleada() {
        return oleada;
    }

    public int getVidas() {
        return nave.getVidas();
    }

    public boolean estaTerminado() {
        return terminado;
    }

    // devuelve el mensaje si todavia se debe mostrar, o null
    public String getMensaje() {
        return tiempoMensaje > 0 ? mensaje : null;
    }
}