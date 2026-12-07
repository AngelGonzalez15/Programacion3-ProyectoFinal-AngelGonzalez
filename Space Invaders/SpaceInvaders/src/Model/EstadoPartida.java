package Model;


import java.io.Serializable;

/*
 * Lo que se guarda en el archivo cuando el jugador guarda la partida (serializacion).
 * Las balas no se guardan: al continuar la partida se empieza sin balas en pantalla.
 */
public class EstadoPartida implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Nave nave;
    private final Formacion formacion;
    private final int puntos;
    private final int oleada;

    public EstadoPartida(Nave nave, Formacion formacion, int puntos, int oleada) {
        this.nave = nave;
        this.formacion = formacion;
        this.puntos = puntos;
        this.oleada = oleada;
    }

    public Nave getNave() {
        return nave;
    }

    public Formacion getFormacion() {
        return formacion;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getOleada() {
        return oleada;
    }
}